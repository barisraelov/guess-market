package guessmarket.dto;

import java.io.Serializable;

/**
 * Account summary plus whether that name is currently connected.
 *
 * <p>The engine does not know about sessions. The server fills {@code online} from its
 * connection list when assembling a {@link SnapshotDTO}.</p>
 */
public final class UserPresenceDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private UserSummaryDTO account;
    private boolean online;

    public UserPresenceDTO() {
    }

    public UserPresenceDTO(UserSummaryDTO account, boolean online) {
        this.account = account;
        this.online = online;
    }

    public UserSummaryDTO getAccount() {
        return account;
    }

    public boolean isOnline() {
        return online;
    }
}
