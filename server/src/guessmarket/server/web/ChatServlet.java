package guessmarket.server.web;

import guessmarket.dto.ChatDeltaDTO;
import guessmarket.dto.ChatMessageDTO;
import guessmarket.dto.ChatPostRequest;
import guessmarket.server.HttpApiException;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "ChatServlet", urlPatterns = "/chat")
public final class ChatServlet extends JsonServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().assertSignedIn(session);
            ChatPostRequest body = HttpBodies.read(request, ChatPostRequest.class);
            ChatMessageDTO posted = facade().postChat(session, body.getText());
            HttpBodies.write(response, HttpServletResponse.SC_OK, posted);
        });
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            ChatDeltaDTO delta = facade().chatDelta(session, parseAfter(request.getParameter("after")));
            HttpBodies.write(response, HttpServletResponse.SC_OK, delta);
        });
    }

    private static long parseAfter(String raw) {
        if (raw == null || raw.isBlank()) {
            return 0L;
        }
        try {
            long after = Long.parseLong(raw.trim());
            if (after < 0L) {
                throw HttpApiException.badRequest(
                        "The after parameter must be a non-negative whole number.");
            }
            return after;
        } catch (NumberFormatException ex) {
            throw HttpApiException.badRequest(
                    "The after parameter must be a non-negative whole number.");
        }
    }
}
