package guessmarket.server.web;

import guessmarket.dto.DepositRequest;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "DepositServlet", urlPatterns = "/me/deposit")
public final class DepositServlet extends JsonServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().assertSignedIn(session);
            DepositRequest body = HttpBodies.read(request, DepositRequest.class);
            UserDetailsDTO updated = facade().deposit(session, body.getAmountCents());
            HttpBodies.write(response, HttpServletResponse.SC_OK, updated);
        });
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }
}
