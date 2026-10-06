package guessmarket.client.fx;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventKindDTO;
import guessmarket.dto.EventStatusDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.HoldingDTO;
import guessmarket.dto.SnapshotDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.dto.UserDetailsDTO;
import guessmarket.dto.UserEventInvolvementDTO;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/**
 * JavaFX view-model for the Account events table. Available rows are composed
 * on the client from the snapshot; they do not create engine involvement.
 */
public final class AccountEventRow {

    public enum Role {
        MARKET_MAKER("Market maker"),
        PARTICIPANT("Participant"),
        AVAILABLE("Available");

        private final String label;

        Role(String label) {
            this.label = label;
        }

        public String label() {
            return label;
        }
    }

    private final int eventId;
    private final String eventName;
    private final EventKindDTO kind;
    private final EventStatusDTO status;
    private final Role role;
    private final UserEventInvolvementDTO involvement;

    private AccountEventRow(int eventId,
                            String eventName,
                            EventKindDTO kind,
                            EventStatusDTO status,
                            Role role,
                            UserEventInvolvementDTO involvement) {
        this.eventId = eventId;
        this.eventName = eventName;
        this.kind = kind;
        this.status = status;
        this.role = role;
        this.involvement = involvement;
    }

    public static AccountEventRow fromInvolvement(UserEventInvolvementDTO involvement) {
        Role role = involvement.isMarketMaker() ? Role.MARKET_MAKER : Role.PARTICIPANT;
        return new AccountEventRow(involvement.getEventId(), involvement.getEventName(),
                involvement.getKind(), involvement.getStatus(), role, involvement);
    }

    public static AccountEventRow available(EventSummaryDTO summary) {
        return new AccountEventRow(summary.getId(), summary.getName(), summary.getKind(),
                summary.getStatus(), Role.AVAILABLE, null);
    }

    public static List<AccountEventRow> fromSnapshot(UserDetailsDTO me, SnapshotDTO snapshot) {
        List<AccountEventRow> rows = new ArrayList<>();
        Set<Integer> seen = new HashSet<>();
        if (me != null && me.getInvolvements() != null) {
            for (UserEventInvolvementDTO involvement : me.getInvolvements()) {
                if (involvement == null) {
                    continue;
                }
                seen.add(involvement.getEventId());
                rows.add(fromInvolvement(involvement));
            }
        }
        if (snapshot != null && snapshot.getEvents() != null) {
            for (EventDetailsDTO event : snapshot.getEvents()) {
                if (event == null || event.getSummary() == null) {
                    continue;
                }
                EventSummaryDTO summary = event.getSummary();
                if (seen.contains(summary.getId())) {
                    continue;
                }
                if (summary.getStatus() == EventStatusDTO.ACTIVE) {
                    rows.add(available(summary));
                }
            }
        }
        return rows;
    }

    public int getEventId() {
        return eventId;
    }

    public String getEventName() {
        return eventName;
    }

    public EventKindDTO getKind() {
        return kind;
    }

    public EventStatusDTO getStatus() {
        return status;
    }

    public Role getRole() {
        return role;
    }

    public String roleLabel() {
        return role.label();
    }

    public boolean available() {
        return role == Role.AVAILABLE;
    }

    public UserEventInvolvementDTO involvement() {
        return involvement;
    }

    public List<HoldingDTO> holdings() {
        return involvement == null ? List.of() : involvement.getHoldings();
    }

    public List<TradeDTO> trades() {
        return involvement == null ? List.of() : involvement.getTradesLatestFirst();
    }
}
