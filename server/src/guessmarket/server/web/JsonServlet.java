package guessmarket.server.web;

import guessmarket.engine.exception.GuessMarketException;
import guessmarket.server.HttpApiException;
import guessmarket.server.HttpExceptionMapping;
import guessmarket.server.ServerFacade;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;

abstract class JsonServlet extends HttpServlet {

    @FunctionalInterface
    interface Work {
        void run() throws IOException;
    }

    @Override
    protected final void service(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String method = request.getMethod();
        if ("GET".equalsIgnoreCase(method)) {
            doGet(request, response);
        } else if ("POST".equalsIgnoreCase(method)) {
            doPost(request, response);
        } else {
            methodNotAllowed(response);
        }
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        methodNotAllowed(response);
    }

    protected final ServerFacade facade() {
        Object value = getServletContext().getAttribute(ServerFacade.ATTRIBUTE);
        if (!(value instanceof ServerFacade facade)) {
            throw new IllegalStateException("Guess Market server facade is not initialized");
        }
        return facade;
    }

    protected final void handle(HttpServletRequest request, HttpServletResponse response, Work work)
            throws IOException {
        try {
            work.run();
        } catch (HttpApiException ex) {
            HttpBodies.error(response, ex.status(), ex.getMessage());
        } catch (GuessMarketException ex) {
            HttpBodies.error(response, HttpExceptionMapping.status(ex), ex.getMessage());
        } catch (RuntimeException ex) {
            getServletContext().log("unexpected error", ex);
            if (!response.isCommitted()) {
                HttpBodies.error(response, 500, "An unexpected error occurred.");
            }
        }
    }

    protected final void methodNotAllowed(HttpServletResponse response) throws IOException {
        HttpBodies.error(response, 405, "This method is not allowed.");
    }
}
