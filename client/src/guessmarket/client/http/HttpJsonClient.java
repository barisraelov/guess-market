package guessmarket.client.http;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonParseException;
import com.google.gson.TypeAdapter;
import com.google.gson.TypeAdapterFactory;
import com.google.gson.reflect.TypeToken;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import com.google.gson.stream.JsonWriter;
import guessmarket.client.api.ApiException;
import guessmarket.client.api.NetworkException;
import guessmarket.dto.ErrorResponse;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.RequestBody;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

/**
 * Synchronous HTTP JSON helper. Callers must not expose {@link Response} or
 * {@link ResponseBody} outside this class. Every {@link Response} is closed.
 */
public final class HttpJsonClient implements AutoCloseable {

    public static final String DEFAULT_BASE_URL = "http://localhost:8080/guess-market";

    private static final MediaType JSON = MediaType.get("application/json; charset=utf-8");
    private static final String UNREACHABLE = "The Guess Market server is not reachable. Please try again.";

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

    private final String baseUrl;
    private final Gson gson;
    private final OkHttpClient http;

    public HttpJsonClient() {
        this(DEFAULT_BASE_URL);
    }

    public HttpJsonClient(String baseUrl) {
        this.baseUrl = trimSlash(baseUrl == null || baseUrl.isBlank() ? DEFAULT_BASE_URL : baseUrl);
        this.gson = new GsonBuilder()
                .disableJdkUnsafe()
                .registerTypeAdapterFactory(JSON_DOUBLE_FACTORY)
                .create();
        this.http = new OkHttpClient.Builder()
                .cookieJar(new SessionCookieJar())
                .connectTimeout(5, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .writeTimeout(30, TimeUnit.SECONDS)
                .retryOnConnectionFailure(false)
                .build();
    }

    public <T> T get(String path, Class<T> type) {
        return execute(new Request.Builder().url(url(path)).get().build(), type);
    }

    public <T> T postJson(String path, Object body, Class<T> type) {
        String json = gson.toJson(body == null ? new Object() : body);
        RequestBody requestBody = RequestBody.create(json, JSON);
        return execute(new Request.Builder().url(url(path)).post(requestBody).build(), type);
    }

    public <T> T postMultipart(String path, String fieldName, String fileName, byte[] content, Class<T> type) {
        RequestBody fileBody = RequestBody.create(content, MediaType.get("application/octet-stream"));
        MultipartBody body = new MultipartBody.Builder()
                .setType(MultipartBody.FORM)
                .addFormDataPart(fieldName, fileName, fileBody)
                .build();
        return execute(new Request.Builder().url(url(path)).post(body).build(), type);
    }

    public void cancelInFlight() {
        http.dispatcher().cancelAll();
    }

    public void clearCookies() {
        ((SessionCookieJar) http.cookieJar()).clear();
    }

    @Override
    public void close() {
        cancelInFlight();
        http.dispatcher().executorService().shutdown();
        http.connectionPool().evictAll();
        try {
            http.dispatcher().executorService().awaitTermination(2, TimeUnit.SECONDS);
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
        }
    }

    private <T> T execute(Request request, Class<T> type) {
        try (Response response = http.newCall(request).execute()) {
            ResponseBody body = response.body();
            String text = body == null ? "" : body.string();
            int code = response.code();
            if (code >= 200 && code < 300) {
                return parseSuccess(text, type);
            }
            throw toApiException(code, text);
        } catch (ApiException ex) {
            throw ex;
        } catch (IOException ex) {
            throw new NetworkException(UNREACHABLE, ex);
        }
    }

    private <T> T parseSuccess(String text, Class<T> type) {
        if (type == Void.class || type == void.class) {
            return null;
        }
        if (text == null || text.isBlank()) {
            throw new ApiException(500, "The server returned an empty response.");
        }
        try {
            T value = gson.fromJson(text, type);
            if (value == null) {
                throw new ApiException(500, "The server returned an empty response.");
            }
            return value;
        } catch (JsonParseException ex) {
            throw new ApiException(500, "The server returned a response that could not be read.");
        }
    }

    private static ApiException toApiException(int status, String text) {
        try {
            ErrorResponse error = new GsonBuilder().disableJdkUnsafe().create()
                    .fromJson(text, ErrorResponse.class);
            if (error != null && error.getError() != null && !error.getError().isBlank()) {
                return new ApiException(status, error.getError());
            }
        } catch (RuntimeException ignored) {
            // fall through to a generic English message
        }
        return new ApiException(status, "The server returned an error.");
    }

    private String url(String path) {
        if (path == null || path.isBlank()) {
            return baseUrl;
        }
        return path.startsWith("/") ? baseUrl + path : baseUrl + "/" + path;
    }

    private static String trimSlash(String value) {
        if (value.endsWith("/")) {
            return value.substring(0, value.length() - 1);
        }
        return value;
    }
}
