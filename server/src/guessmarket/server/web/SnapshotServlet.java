package guessmarket.server.web;

import guessmarket.dto.SnapshotDTO;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

@WebServlet(name = "SnapshotServlet", urlPatterns = "/snapshot")
public final class SnapshotServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            SnapshotDTO snapshot = facade().snapshot(request.getSession(false));
            HttpBodies.write(response, HttpServletResponse.SC_OK, snapshot);
        });
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }
}
