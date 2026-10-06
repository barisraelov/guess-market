package guessmarket.server.web;

import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LogoutServlet", urlPatterns = "/logout")
public final class LogoutServlet extends JsonServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().logout(session);
            HttpBodies.write(response, HttpServletResponse.SC_OK, new LogoutOk());
        });
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }

    private static final class LogoutOk {
        @SuppressWarnings("unused")
        private final String status = "signed out";
    }
}
