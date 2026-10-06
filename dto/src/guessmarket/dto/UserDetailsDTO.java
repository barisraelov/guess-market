package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * The full picture of one user: the summary, the cash ledger, and every event they have
 * touched or that they own.
 */
public final class UserDetailsDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private UserSummaryDTO summary;
    private List<AccountEntryDTO> ledger;
    private List<UserEventInvolvementDTO> involvements;

    public UserDetailsDTO() {
    }

    public UserDetailsDTO(UserSummaryDTO summary,
                          List<AccountEntryDTO> ledger,
                          List<UserEventInvolvementDTO> involvements) {
        this.summary = summary;
        this.ledger = DtoLists.copy(ledger);
        this.involvements = DtoLists.copy(involvements);
    }

    public UserSummaryDTO getSummary() {
        return summary;
    }

    public List<AccountEntryDTO> getLedger() {
        return DtoLists.view(ledger);
    }

    public List<UserEventInvolvementDTO> getInvolvements() {
        return DtoLists.view(involvements);
    }
}
