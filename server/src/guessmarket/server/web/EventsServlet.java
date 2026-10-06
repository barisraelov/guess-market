package guessmarket.server.web;

import guessmarket.dto.CloseRequest;
import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.LmsrBuyRequest;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PlaceOrderRequest;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.server.json.HttpBodies;

import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebServlet(name = "EventsServlet", urlPatterns = {"/events", "/events/*"})
public final class EventsServlet extends JsonServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().assertSignedIn(session);
            EventPath path = EventPaths.parse(request.getPathInfo());
            if (path.action() != EventPath.Action.EVENT) {
                methodNotAllowed(response);
                return;
            }
            EventDetailsDTO details = facade().eventDetails(session, path.eventId());
            HttpBodies.write(response, HttpServletResponse.SC_OK, details);
        });
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) throws IOException {
        handle(request, response, () -> {
            HttpSession session = request.getSession(false);
            facade().assertSignedIn(session);
            EventPath path = EventPaths.parse(request.getPathInfo());
            switch (path.action()) {
                case COLLECTION, EVENT -> methodNotAllowed(response);
                case OPEN -> {
                    OpenResultDTO opened = facade().openEvent(session, path.eventId());
                    HttpBodies.write(response, HttpServletResponse.SC_OK, opened);
                }
                case CLOSE -> {
                    CloseRequest body = HttpBodies.read(request, CloseRequest.class);
                    CloseResultDTO closed = facade().closeEvent(session, path.eventId(),
                            body.getWinningOptionNumber());
                    HttpBodies.write(response, HttpServletResponse.SC_OK, closed);
                }
                case LMSR_BUY -> {
                    LmsrBuyRequest body = HttpBodies.read(request, LmsrBuyRequest.class);
                    PurchaseResultDTO bought = facade().buyLmsrShares(session, path.eventId(),
                            body.getOptionNumber(), body.getQuantity());
                    HttpBodies.write(response, HttpServletResponse.SC_OK, bought);
                }
                case ORDERS -> {
                    PlaceOrderRequest body = HttpBodies.read(request, PlaceOrderRequest.class);
                    OrderResultDTO placed = facade().placeOrder(session, path.eventId(),
                            body.getOptionNumber(), body.getSide(), body.getQuantity(), body.getPriceCents());
                    HttpBodies.write(response, HttpServletResponse.SC_OK, placed);
                }
                case CANCEL_ORDER -> {
                    OrderResultDTO cancelled = facade().cancelOrder(session, path.eventId(), path.orderId());
                    HttpBodies.write(response, HttpServletResponse.SC_OK, cancelled);
                }
            }
        });
    }
}
