package guessmarket.server.web;

import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.impl.GuessMarketEngineImpl;
import guessmarket.server.ServerFacade;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

@WebListener
public final class AppContextListener implements ServletContextListener {

    @Override
    public void contextInitialized(ServletContextEvent event) {
        GuessMarketEngine engine = new GuessMarketEngineImpl();
        ServerFacade facade = new ServerFacade(engine);
        event.getServletContext().setAttribute(ServerFacade.ATTRIBUTE, facade);
    }

    @Override
    public void contextDestroyed(ServletContextEvent event) {
        event.getServletContext().removeAttribute(ServerFacade.ATTRIBUTE);
    }
}
