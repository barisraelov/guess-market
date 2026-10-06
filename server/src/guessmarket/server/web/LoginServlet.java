package guessmarket.server.web;

import guessmarket.dto.LoginRequest;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "LoginServlet", urlPatterns = "/login")
public final class LoginServlet extends JsonServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            LoginRequest body = HttpBodies.read(request, LoginRequest.class);
            HttpSession session = request.getSession(true);
            UserSummaryDTO account = facade().login(body.getUserName(), session);
            HttpBodies.write(response, HttpServletResponse.SC_OK, account);
        });
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }
}
