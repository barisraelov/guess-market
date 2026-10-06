package guessmarket.client.fx;

import java.util.concurrent.atomic.AtomicLong;

/**
 * Guards the JavaFX screens against stale login, snapshot and mutation callbacks
 * after Logout or window close.
 */
public final class UiSession {

    private final AtomicLong generation = new AtomicLong(1L);
    private volatile boolean loggedIn;
    private volatile boolean closed;
    private volatile String userName;

    public long generation() {
        return generation.get();
    }

    public boolean isCurrent(long epoch) {
        return !closed && epoch == generation.get();
    }

    public long invalidate() {
        loggedIn = false;
        userName = null;
        return generation.incrementAndGet();
    }

    public boolean beginShutdown() {
        if (closed) {
            return false;
        }
        closed = true;
        loggedIn = false;
        generation.incrementAndGet();
        return true;
    }

    public boolean isClosed() {
        return closed;
    }

    public boolean isLoggedIn() {
        return loggedIn && !closed;
    }

    public void markLoggedIn(String name) {
        loggedIn = true;
        userName = name;
    }

    public String userName() {
        return userName;
    }
}
