package guessmarket.server.json;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import guessmarket.dto.ErrorResponse;
import guessmarket.server.HttpApiException;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/**
 * JSON request/response helpers. Callers must not hold the server lock while writing.
 */
public final class HttpBodies {

    public static final int MAX_JSON_BODY_BYTES = 64 * 1024;

    private static final TypeAdapter<Double> JSON_DOUBLE = new TypeAdapter<>() {
        @Override
        public void write(JsonWriter out, Double value) throws IOException {
            if (value == null || Double.isNaN(value) || Double.isInfinite(value)) {
                boolean previous = out.getSerializeNulls();
                out.setSerializeNulls(true);
                try {
                    out.nullValue();
                } finally {
                    out.setSerializeNulls(previous);
                }
                return;
            }
            out.value(value);
        }

        @Override
        public Double read(JsonReader in) throws IOException {
            if (in.peek() == JsonToken.NULL) {
                in.nextNull();
                return Double.NaN;
            }
            return in.nextDouble();
        }
    };

    private static final TypeAdapterFactory JSON_DOUBLE_FACTORY = new TypeAdapterFactory() {
        @Override
        public <T> TypeAdapter<T> create(Gson gson, TypeToken<T> type) {
            Class<?> raw = type.getRawType();
            if (raw != double.class && raw != Double.class) {
                return null;
            }
            @SuppressWarnings("unchecked")
            TypeAdapter<T> adapter = (TypeAdapter<T>) JSON_DOUBLE;
            return adapter;
        }
    };

    private static final Gson GSON = new GsonBuilder()
            .disableJdkUnsafe()
            .registerTypeAdapterFactory(JSON_DOUBLE_FACTORY)
            .create();

    private HttpBodies() {
    }

    public static Gson gson() {
        return GSON;
    }

    public static <T> T read(HttpServletRequest request, Class<T> type) throws IOException {
        request.setCharacterEncoding(StandardCharsets.UTF_8.name());
        long declared = request.getContentLengthLong();
        if (declared > MAX_JSON_BODY_BYTES) {
            throw HttpApiException.jsonTooLarge();
        }
        byte[] rawBytes;
        try (InputStream in = request.getInputStream()) {
            rawBytes = in.readNBytes(MAX_JSON_BODY_BYTES + 1);
        }
        if (rawBytes.length > MAX_JSON_BODY_BYTES) {
            throw HttpApiException.jsonTooLarge();
        }
        String raw = new String(rawBytes, StandardCharsets.UTF_8);
        if (raw.isBlank()) {
            throw HttpApiException.badRequest("The request body is not valid JSON.");
        }
        try {
            T value = GSON.fromJson(raw, type);
            if (value == null) {
                throw HttpApiException.badRequest("The request body is not valid JSON.");
            }
            return value;
        } catch (JsonParseException ex) {
            throw HttpApiException.badRequest("The request body is not valid JSON.");
        }
    }

    public static void write(HttpServletResponse response, int status, Object body) throws IOException {
        byte[] bytes = GSON.toJson(body).getBytes(StandardCharsets.UTF_8);
        response.setStatus(status);
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType("application/json; charset=UTF-8");
        response.setContentLength(bytes.length);
        response.getOutputStream().write(bytes);
    }

    public static void error(HttpServletResponse response, int status, String message) throws IOException {
        write(response, status, new ErrorResponse(message));
    }
}
