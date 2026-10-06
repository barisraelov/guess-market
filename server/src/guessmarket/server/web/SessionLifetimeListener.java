package guessmarket.server.web;

import guessmarket.server.ServerFacade;

import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.HttpSessionEvent;
import jakarta.servlet.http.HttpSessionListener;

@WebListener
public final class SessionLifetimeListener implements HttpSessionListener {

    @Override
    public void sessionDestroyed(HttpSessionEvent event) {
        Object value = event.getSession().getServletContext().getAttribute(ServerFacade.ATTRIBUTE);
        if (value instanceof ServerFacade facade) {
            facade.releaseSession(event.getSession().getId());
        }
    }
}
