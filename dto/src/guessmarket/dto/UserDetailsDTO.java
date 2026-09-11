package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The full picture of one user: the summary, the cash ledger, and every event they have
 * touched or that they own.
 */
public final class UserDetailsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final UserSummaryDTO summary;
    private final List<AccountEntryDTO> ledger;
    private final List<UserEventInvolvementDTO> involvements;

    public UserDetailsDTO(UserSummaryDTO summary,
                          List<AccountEntryDTO> ledger,
                          List<UserEventInvolvementDTO> involvements) {
        this.summary = summary;
        this.ledger = Collections.unmodifiableList(new ArrayList<>(ledger));
        this.involvements = Collections.unmodifiableList(new ArrayList<>(involvements));
    }

    public UserSummaryDTO getSummary() {
        return summary;
    }

    public List<AccountEntryDTO> getLedger() {
        return ledger;
    }

    public List<UserEventInvolvementDTO> getInvolvements() {
        return involvements;
    }
}
