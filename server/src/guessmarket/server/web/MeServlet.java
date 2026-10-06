package guessmarket.server.web;

import guessmarket.dto.UserDetailsDTO;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "MeServlet", urlPatterns = "/me")
public final class MeServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            UserDetailsDTO details = facade().me(request.getSession(false));
            HttpBodies.write(response, HttpServletResponse.SC_OK, details);
        });
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }
}
