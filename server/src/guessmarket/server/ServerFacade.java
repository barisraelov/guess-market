package guessmarket.server;

import guessmarket.dto.ChatDeltaDTO;
import guessmarket.dto.ChatLimits;
import guessmarket.dto.ChatMessageDTO;
import guessmarket.dto.CloseResultDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.OpenResultDTO;
import guessmarket.dto.OrderResultDTO;
import guessmarket.dto.PurchaseResultDTO;
import guessmarket.dto.SideDTO;
import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.UploadResultDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserNameLimits;
import guessmarket.dto.UserPresenceDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.engine.api.GuessMarketEngine;
import guessmarket.engine.exception.DuplicateEventNameException;
import guessmarket.engine.exception.EmptyUserNameException;
import guessmarket.engine.exception.EventImportException;
import guessmarket.engine.exception.GuessMarketException;
import guessmarket.engine.exception.InvalidDepositException;
import guessmarket.engine.exception.UserNameTooLongException;
import guessmarket.engine.importing.PreparedEventImportDTO;
import guessmarket.engine.model.Names;

import jakarta.servlet.http.HttpSession;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Single server-side service: one engine, one lock, the online registry and the
 * session-to-identity map. Servlets must not keep a second lock.
 *
 * <p>HTTP response bodies are written only after the lock is released.</p>
 */
public final class ServerFacade {

    public static final String ATTRIBUTE = "guessmarket.server.ServerFacade";
    public static final int SESSION_TIMEOUT_SECONDS = 120;

    static final String SESSION_DISPLAY = "guessmarket.displayName";
    static final String SESSION_KEY = "guessmarket.nameKey";

    private final GuessMarketEngine engine;
    private final ReentrantReadWriteLock lock = new ReentrantReadWriteLock();
    private final Map<String, String> onlineByKey = new LinkedHashMap<>();
    private final Map<String, String> sessionIdToKey = new LinkedHashMap<>();
    private final Set<String> retiringSessionIds = new HashSet<>();
    private final ChatLog chatLog = new ChatLog();
    private long stateVersion;

    public ServerFacade(GuessMarketEngine engine) {
        this.engine = engine;
    }

    public UserSummaryDTO login(String rawName, HttpSession session) {
        lock.writeLock().lock();
        try {
            String sessionId = requireLiveSessionId(session);
            if (retiringSessionIds.contains(sessionId)) {
                throw HttpApiException.unauthorized();
            }
            String boundKey = sessionIdToKey.get(sessionId);
            if (boundKey != null) {
                String current = onlineByKey.get(boundKey);
                throw HttpApiException.alreadySignedIn(current == null ? boundKey : current);
            }

            String displayName = Names.display(rawName);
            if (displayName.isEmpty()) {
                throw HttpApiException.badRequest(UserNameLimits.EMPTY);
            }
            if (UserNameLimits.tooLong(displayName)) {
                throw HttpApiException.badRequest(UserNameLimits.TOO_LONG);
            }
            String key = Names.key(rawName);
            if (key.isEmpty()) {
                throw HttpApiException.badRequest(UserNameLimits.EMPTY);
            }
            if (onlineByKey.containsKey(key)) {
                throw HttpApiException.nameTaken(onlineByKey.get(key));
            }

            UserSummaryDTO account;
            try {
                account = engine.registerOrGetUser(rawName);
            } catch (EmptyUserNameException | UserNameTooLongException ex) {
                throw HttpApiException.badRequest(ex.getMessage());
            }
            String display = account.getName();
            String liveKey = Names.key(display);
            onlineByKey.put(liveKey, display);
            sessionIdToKey.put(sessionId, liveKey);
            try {
                session.setAttribute(SESSION_DISPLAY, display);
                session.setAttribute(SESSION_KEY, liveKey);
                session.setMaxInactiveInterval(SESSION_TIMEOUT_SECONDS);
            } catch (IllegalStateException ex) {
                releaseSessionLocked(sessionId);
                throw HttpApiException.unauthorized();
            }
            noteSnapshotChangeLocked();
            return account;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void logout(HttpSession session) {
        String sessionId = requireLiveSessionId(session);
        lock.writeLock().lock();
        try {
            if (!sessionIdToKey.containsKey(sessionId)) {
                throw HttpApiException.unauthorized();
            }
            retiringSessionIds.add(sessionId);
            releaseSessionLocked(sessionId);
        } finally {
            lock.writeLock().unlock();
        }
        try {
            session.invalidate();
        } catch (IllegalStateException ignored) {
            // already invalidated; sessionDestroyed still clears retiring
        }
        finishRetiring(sessionId);
    }

    /**
     * Idempotent. Safe to call from logout and from {@code HttpSessionListener}.
     */
    public void releaseSession(String sessionId) {
        if (sessionId == null) {
            return;
        }
        lock.writeLock().lock();
        try {
            releaseSessionLocked(sessionId);
            retiringSessionIds.remove(sessionId);
        } finally {
            lock.writeLock().unlock();
        }
    }

    public void assertSignedIn(HttpSession session) {
        lock.readLock().lock();
        try {
            requireSignedInLocked(session);
        } finally {
            lock.readLock().unlock();
        }
    }

    public SnapshotDTO snapshot(HttpSession session) {
        lock.readLock().lock();
        try {
            String display = requireSignedInLocked(session);
            List<EventDetailsDTO> events = new ArrayList<>();
            for (EventSummaryDTO summary : engine.getAllEvents()) {
                events.add(engine.getEventDetails(summary.getId()));
            }
            List<UserPresenceDTO> users = new ArrayList<>();
            for (UserSummaryDTO account : engine.getAllUsers()) {
                boolean online = onlineByKey.containsKey(Names.key(account.getName()));
                users.add(new UserPresenceDTO(account, online));
            }
            UserDetailsDTO currentUser = engine.getUserDetails(display);
            return new SnapshotDTO(events, users, currentUser, stateVersion);
        } finally {
            lock.readLock().unlock();
        }
    }

    public UserDetailsDTO me(HttpSession session) {
        lock.readLock().lock();
        try {
            String display = requireSignedInLocked(session);
            return engine.getUserDetails(display);
        } finally {
            lock.readLock().unlock();
        }
    }

    public UserDetailsDTO deposit(HttpSession session, long amountCents) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            if (amountCents <= 0L) {
                throw HttpApiException.badRequest(
                        "Deposit amount must be a positive whole number of dollars, expressed as cents.");
            }
            if (amountCents % 100L != 0L) {
                throw HttpApiException.badRequest(
                        "Deposit amount must be a whole number of dollars (cents must be divisible by 100).");
            }
            try {
                UserDetailsDTO deposited = engine.deposit(display, amountCents);
                noteSnapshotChangeLocked();
                return deposited;
            } catch (InvalidDepositException ex) {
                throw HttpApiException.badRequest(ex.getMessage());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Parses and validates an uploaded XML document. Must not be called under the
     * server lock: XSD/JAXB work is expensive and does not read live state.
     */
    public PreparedEventImportDTO prepareEventImport(byte[] xml) {
        if (xml == null || xml.length == 0) {
            throw HttpApiException.badRequest("The uploaded file is empty.");
        }
        try {
            return engine.prepareEventImport(xml);
        } catch (GuessMarketException ex) {
            throw HttpApiException.badRequest(ex.getMessage());
        }
    }

    /**
     * Appends a previously prepared import. Re-checks the session under the single
     * write-lock. The market-maker name is taken only from that session.
     */
    public UploadResultDTO commitEventImport(HttpSession session,
                                             PreparedEventImportDTO prepared,
                                             String originalFileName) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            try {
                UploadResultDTO committed = engine.commitEventImport(prepared, display);
                noteSnapshotChangeLocked();
                String name = originalFileName == null || originalFileName.isBlank()
                        ? "events.xml"
                        : originalFileName;
                return new UploadResultDTO(name, committed.getEventsAdded(), committed.getEventSummaries());
            } catch (DuplicateEventNameException ex) {
                throw HttpApiException.conflict(ex.getMessage());
            } catch (EventImportException ex) {
                throw HttpApiException.badRequest(ex.getMessage());
            }
        } finally {
            lock.writeLock().unlock();
        }
    }

    public EventDetailsDTO eventDetails(HttpSession session, int eventId) {
        lock.readLock().lock();
        try {
            requireSignedInLocked(session);
            return engine.getEventDetails(eventId);
        } finally {
            lock.readLock().unlock();
        }
    }

    public OpenResultDTO openEvent(HttpSession session, int eventId) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            OpenResultDTO opened = engine.openEvent(display, eventId);
            noteSnapshotChangeLocked();
            return opened;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public CloseResultDTO closeEvent(HttpSession session, int eventId, int winningOptionNumber) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            CloseResultDTO closed = engine.closeEvent(display, eventId, winningOptionNumber);
            noteSnapshotChangeLocked();
            return closed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public PurchaseResultDTO buyLmsrShares(HttpSession session, int eventId, int optionNumber, long quantity) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            PurchaseResultDTO bought = engine.buyLmsrShares(display, eventId, optionNumber, quantity);
            noteSnapshotChangeLocked();
            return bought;
        } finally {
            lock.writeLock().unlock();
        }
    }

    public OrderResultDTO placeOrder(HttpSession session,
                                     int eventId,
                                     int optionNumber,
                                     SideDTO side,
                                     long quantity,
                                     long priceCents) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            OrderResultDTO placed = engine.placeOrder(display, eventId, optionNumber, side, quantity, priceCents);
            noteSnapshotChangeLocked();
            return placed;
        } finally {
            lock.writeLock().unlock();
        }
    }

    /**
     * Validates text outside the lock, then assigns sequence, timestamp and sender
     * under the single write-lock.
     */
    public ChatMessageDTO postChat(HttpSession session, String rawText) {
        String text = ChatLimits.stripped(rawText);
        if (text.isEmpty()) {
            throw HttpApiException.badRequest(ChatLimits.EMPTY_MESSAGE);
        }
        if (ChatLimits.tooLong(text)) {
            throw HttpApiException.badRequest(ChatLimits.TOO_LONG);
        }
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            return chatLog.add(display, text, System.currentTimeMillis());
        } finally {
            lock.writeLock().unlock();
        }
    }

    public ChatDeltaDTO chatDelta(HttpSession session, long after) {
        lock.readLock().lock();
        try {
            requireSignedInLocked(session);
            return chatLog.delta(after);
        } finally {
            lock.readLock().unlock();
        }
    }

    public OrderResultDTO cancelOrder(HttpSession session, int eventId, long orderId) {
        lock.writeLock().lock();
        try {
            String display = requireSignedInLocked(session);
            OrderResultDTO cancelled = engine.cancelOrder(display, eventId, orderId);
            noteSnapshotChangeLocked();
            return cancelled;
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void finishRetiring(String sessionId) {
        lock.writeLock().lock();
        try {
            retiringSessionIds.remove(sessionId);
        } finally {
            lock.writeLock().unlock();
        }
    }

    private void releaseSessionLocked(String sessionId) {
        String key = sessionIdToKey.remove(sessionId);
        if (key != null) {
            onlineByKey.remove(key);
            noteSnapshotChangeLocked();
        }
    }

    private void noteSnapshotChangeLocked() {
        stateVersion++;
    }

    private String requireSignedInLocked(HttpSession session) {
        String sessionId = requireLiveSessionId(session);
        if (retiringSessionIds.contains(sessionId)) {
            throw HttpApiException.unauthorized();
        }
        String mappedKey = sessionIdToKey.get(sessionId);
        if (mappedKey == null || !onlineByKey.containsKey(mappedKey)) {
            throw HttpApiException.unauthorized();
        }
        Object displayAttr;
        Object keyAttr;
        try {
            displayAttr = session.getAttribute(SESSION_DISPLAY);
            keyAttr = session.getAttribute(SESSION_KEY);
        } catch (IllegalStateException ex) {
            throw HttpApiException.unauthorized();
        }
        if (!(displayAttr instanceof String display)
                || display.isEmpty()
                || !(keyAttr instanceof String key)
                || !mappedKey.equals(key)) {
            throw HttpApiException.unauthorized();
        }
        return display;
    }

    private static String requireLiveSessionId(HttpSession session) {
        if (session == null) {
            throw HttpApiException.unauthorized();
        }
        try {
            return session.getId();
        } catch (IllegalStateException ex) {
            throw HttpApiException.unauthorized();
        }
    }
}
