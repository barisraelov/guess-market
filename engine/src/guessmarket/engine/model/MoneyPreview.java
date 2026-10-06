package guessmarket.engine.model;

import guessmarket.engine.money.Cents;

import java.util.HashMap;
import java.util.Map;

/**
 * Running totals used to prove a mutation fits in {@code long} before any real state changes.
 *
 * <p>Each user and option is updated in the same order the corresponding apply path will
 * run, so a later fill or mint sees the accumulated holdings, cash and participation totals
 * rather than the original values.</p>
 */
final class MoneyPreview {

    private final Map<String, Long> cash = new HashMap<>();
    private final Map<String, Long> cashIn = new HashMap<>();
    private final Map<String, Long> cashOut = new HashMap<>();
    private final Map<String, long[]> shares = new HashMap<>();
    private final Map<String, long[]> totalPaid = new HashMap<>();
    private final Map<String, long[]> totalCommission = new HashMap<>();
    private final int optionCount;
    private long eventBalance;
    private long commissionCollected;
    private final long[] optionShares;

    MoneyPreview(GuessEvent event) {
        this.optionCount = event.getOptionCount();
        this.eventBalance = event.getAccount().getBalanceCents();
        this.commissionCollected = event.getAccount().getCommissionCollectedCents();
        this.optionShares = new long[optionCount];
        for (int i = 0; i < optionCount; i++) {
            optionShares[i] = event.getOptions().get(i).getSharesBought();
        }
        for (EventParticipation participation : event.getParticipations()) {
            String key = participation.getUserKey();
            cashIn.put(key, participation.getCashInCents());
            cashOut.put(key, participation.getCashOutCents());
            long[] held = new long[optionCount];
            long[] paid = new long[optionCount];
            long[] fees = new long[optionCount];
            for (int i = 0; i < optionCount; i++) {
                held[i] = participation.getHolding(i).getShares();
                paid[i] = participation.getHolding(i).getTotalPaidCents();
                fees[i] = participation.getHolding(i).getTotalCommissionCents();
            }
            shares.put(key, held);
            totalPaid.put(key, paid);
            totalCommission.put(key, fees);
        }
    }

    void observe(User user) {
        cash.putIfAbsent(user.getKey(), user.getCashCents());
        ensureBooks(user.getKey());
    }

    void debit(String key, long amountCents) {
        cash.put(key, Cents.minus(requireCash(key), amountCents));
    }

    void credit(String key, long amountCents) {
        cash.put(key, Cents.plus(requireCash(key), amountCents));
    }

    void paid(String key, long amountCents) {
        cashOut.put(key, Cents.plus(cashOut.get(key), amountCents));
    }

    void received(String key, long amountCents) {
        cashIn.put(key, Cents.plus(cashIn.get(key), amountCents));
    }

    void addBought(String key, int optionIndex, long quantity, long paidCents, long commissionCents) {
        long[] held = shares.get(key);
        held[optionIndex] = Cents.plus(held[optionIndex], quantity);
        long[] paid = totalPaid.get(key);
        paid[optionIndex] = Cents.plus(paid[optionIndex], paidCents);
        long[] fees = totalCommission.get(key);
        fees[optionIndex] = Cents.plus(fees[optionIndex], commissionCents);
    }

    void addHoldingCommission(String key, int optionIndex, long commissionCents) {
        long[] fees = totalCommission.get(key);
        fees[optionIndex] = Cents.plus(fees[optionIndex], commissionCents);
    }

    void removeSold(String key, int optionIndex, long quantity) {
        long[] held = shares.get(key);
        held[optionIndex] = Cents.minus(held[optionIndex], quantity);
    }

    void eventDeposit(long amountCents) {
        eventBalance = Cents.plus(eventBalance, amountCents);
    }

    void eventWithdraw(long amountCents) {
        eventBalance = Cents.minus(eventBalance, amountCents);
    }

    void noteCommission(long amountCents) {
        commissionCollected = Cents.plus(commissionCollected, amountCents);
    }

    void addOptionShares(int optionIndex, long quantity) {
        optionShares[optionIndex] = Cents.plus(optionShares[optionIndex], quantity);
    }

    long eventBalance() {
        return eventBalance;
    }

    private void ensureBooks(String key) {
        cashIn.putIfAbsent(key, 0L);
        cashOut.putIfAbsent(key, 0L);
        shares.putIfAbsent(key, new long[optionCount]);
        totalPaid.putIfAbsent(key, new long[optionCount]);
        totalCommission.putIfAbsent(key, new long[optionCount]);
    }

    private long requireCash(String key) {
        Long value = cash.get(key);
        if (value == null) {
            throw new IllegalStateException("money preview is missing cash for " + key);
        }
        return value;
    }
}
