package guessmarket.server.web;

import guessmarket.server.HttpApiException;

/**
 * Central parser for {@code /events/...} paths and numeric identifiers.
 */
public final class EventPaths {

    private EventPaths() {
    }

    public static EventPath parse(String pathInfo) {
        String[] segments = segments(pathInfo);
        if (segments.length == 0) {
            return EventPath.collection();
        }
        int eventId = parseEventId(segments[0]);
        if (segments.length == 1) {
            return EventPath.event(eventId);
        }
        if (segments.length == 2 && "open".equals(segments[1])) {
            return EventPath.open(eventId);
        }
        if (segments.length == 2 && "close".equals(segments[1])) {
            return EventPath.close(eventId);
        }
        if (segments.length == 2 && "orders".equals(segments[1])) {
            return EventPath.orders(eventId);
        }
        if (segments.length == 3 && "lmsr".equals(segments[1]) && "buy".equals(segments[2])) {
            return EventPath.lmsrBuy(eventId);
        }
        if (segments.length == 4 && "orders".equals(segments[1]) && "cancel".equals(segments[3])) {
            return EventPath.cancel(eventId, parseOrderId(segments[2]));
        }
        throw HttpApiException.badRequest("This event path is not valid.");
    }

    private static String[] segments(String pathInfo) {
        if (pathInfo == null || pathInfo.isBlank() || "/".equals(pathInfo)) {
            return new String[0];
        }
        String trimmed = pathInfo.startsWith("/") ? pathInfo.substring(1) : pathInfo;
        if (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        if (trimmed.isEmpty()) {
            return new String[0];
        }
        String[] parts = trimmed.split("/", -1);
        for (String part : parts) {
            if (part.isEmpty()) {
                throw HttpApiException.badRequest("This event path is not valid.");
            }
        }
        return parts;
    }

    private static int parseEventId(String raw) {
        long value = parsePositiveLong(raw, "Event id");
        if (value > Integer.MAX_VALUE) {
            throw HttpApiException.badRequest("Event id must be a positive integer.");
        }
        return (int) value;
    }

    private static long parseOrderId(String raw) {
        return parsePositiveLong(raw, "Order id");
    }

    private static long parsePositiveLong(String raw, String label) {
        if (raw == null || raw.isEmpty() || !digitsOnly(raw)) {
            throw HttpApiException.badRequest(label + " must be a positive integer.");
        }
        try {
            long value = Long.parseLong(raw);
            if (value <= 0L) {
                throw HttpApiException.badRequest(label + " must be a positive integer.");
            }
            return value;
        } catch (NumberFormatException ex) {
            throw HttpApiException.badRequest(label + " must be a positive integer.");
        }
    }

    private static boolean digitsOnly(String raw) {
        for (int i = 0; i < raw.length(); i++) {
            char ch = raw.charAt(i);
            if (ch < '0' || ch > '9') {
                return false;
            }
        }
        return true;
    }
}
