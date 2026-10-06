package guessmarket.server.web;

public record EventPath(EventPath.Action action, int eventId, long orderId) {

    public enum Action {
        COLLECTION,
        EVENT,
        OPEN,
        CLOSE,
        LMSR_BUY,
        ORDERS,
        CANCEL_ORDER
    }

    static EventPath collection() {
        return new EventPath(Action.COLLECTION, 0, 0L);
    }

    static EventPath event(int eventId) {
        return new EventPath(Action.EVENT, eventId, 0L);
    }

    static EventPath open(int eventId) {
        return new EventPath(Action.OPEN, eventId, 0L);
    }

    static EventPath close(int eventId) {
        return new EventPath(Action.CLOSE, eventId, 0L);
    }

    static EventPath lmsrBuy(int eventId) {
        return new EventPath(Action.LMSR_BUY, eventId, 0L);
    }

    static EventPath orders(int eventId) {
        return new EventPath(Action.ORDERS, eventId, 0L);
    }

    static EventPath cancel(int eventId, long orderId) {
        return new EventPath(Action.CANCEL_ORDER, eventId, orderId);
    }
}
