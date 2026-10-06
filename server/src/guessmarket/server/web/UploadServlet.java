package guessmarket.server.web;

import guessmarket.dto.UploadResultDTO;
import guessmarket.engine.importing.PreparedEventImportDTO;
import guessmarket.server.HttpApiException;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.io.InputStream;

@WebServlet(name = "UploadServlet", urlPatterns = "/events/upload")
@MultipartConfig(
        maxFileSize = UploadServlet.MAX_FILE_BYTES,
        fileSizeThreshold = UploadServlet.FILE_SIZE_THRESHOLD,
        maxRequestSize = UploadServlet.MAX_REQUEST_BYTES
)
public final class UploadServlet extends JsonServlet {

    static final long MAX_FILE_BYTES = 5L * 1024L * 1024L;
    static final int FILE_SIZE_THRESHOLD = 5 * 1024 * 1024;
    static final long MAX_REQUEST_BYTES = MAX_FILE_BYTES + 64L * 1024L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().assertSignedIn(session);

            Part part = filePart(request);
            String submitted = part.getSubmittedFileName();
            byte[] xml = readPartBytes(part);
            if (xml.length == 0) {
                throw HttpApiException.badRequest("The uploaded file is empty.");
            }

            String originalFileName = UploadedFileNames.displayBasename(submitted);
            PreparedEventImportDTO prepared = facade().prepareEventImport(xml);
            UploadResultDTO result = facade().commitEventImport(session, prepared, originalFileName);
            HttpBodies.write(response, HttpServletResponse.SC_OK, result);
        });
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }

    private static Part filePart(HttpServletRequest request) {
        try {
            Part part = request.getPart("file");
            if (part == null) {
                throw HttpApiException.badRequest("A file part named \"file\" is required.");
            }
            return part;
        } catch (HttpApiException ex) {
            throw ex;
        } catch (IllegalStateException ex) {
            throw HttpApiException.payloadTooLarge();
        } catch (ServletException ex) {
            if (isSizeLimitExceeded(ex)) {
                throw HttpApiException.payloadTooLarge();
            }
            throw HttpApiException.badRequest("A multipart file upload is required.");
        } catch (IOException ex) {
            if (isSizeLimitExceeded(ex)) {
                throw HttpApiException.payloadTooLarge();
            }
            throw HttpApiException.badRequest("The uploaded file could not be read.");
        }
    }

    private static byte[] readPartBytes(Part part) {
        try {
            try (InputStream in = part.getInputStream()) {
                return in.readAllBytes();
            }
        } catch (IllegalStateException ex) {
            throw HttpApiException.payloadTooLarge();
        } catch (IOException ex) {
            if (isSizeLimitExceeded(ex)) {
                throw HttpApiException.payloadTooLarge();
            }
            throw HttpApiException.badRequest("The uploaded file could not be read.");
        } finally {
            try {
                part.delete();
            } catch (IOException ignored) {
                // the byte[] is the only copy we keep; a leftover temp file is still a test failure
            }
        }
    }

    private static boolean isSizeLimitExceeded(Throwable error) {
        Throwable current = error;
        while (current != null) {
            String type = current.getClass().getName();
            String message = current.getMessage() == null ? "" : current.getMessage();
            if (type.contains("FileSizeLimit")
                    || type.contains("SizeLimitExceeded")
                    || message.contains("maxFileSize")
                    || message.contains("maxRequestSize")
                    || message.contains("maximum permitted size")
                    || message.contains("exceeds the configured maximum")
                    || message.contains("exceeds its maximum")) {
                return true;
            }
            current = current.getCause();
        }
        return false;
    }
}
