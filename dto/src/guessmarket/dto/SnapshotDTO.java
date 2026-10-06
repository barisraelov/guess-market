package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Full pull payload for a logged-in client: every event, every account with presence,
 * and the caller's own details.
 *
 * <p>Presence is assembled by the server. The engine never sets {@code online}.</p>
 *
 * <p>{@code stateVersion} is a pure long. It is not a JavaFX property and the DTO has no
 * UI dependency. Clients apply a snapshot when the version is new for that session.</p>
 */
public final class SnapshotDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private List<EventDetailsDTO> events;
    private List<UserPresenceDTO> users;
    private UserDetailsDTO currentUser;
    private long stateVersion;

    public SnapshotDTO() {
    }

    public SnapshotDTO(List<EventDetailsDTO> events,
                       List<UserPresenceDTO> users,
                       UserDetailsDTO currentUser) {
        this(events, users, currentUser, 0L);
    }

    public SnapshotDTO(List<EventDetailsDTO> events,
                       List<UserPresenceDTO> users,
                       UserDetailsDTO currentUser,
                       long stateVersion) {
        this.events = DtoLists.copy(events);
        this.users = DtoLists.copy(users);
        this.currentUser = currentUser;
        this.stateVersion = stateVersion;
    }

    public List<EventDetailsDTO> getEvents() {
        return DtoLists.view(events);
    }

    public List<UserPresenceDTO> getUsers() {
        return DtoLists.view(users);
    }

    public UserDetailsDTO getCurrentUser() {
        return currentUser;
    }

    public long getStateVersion() {
        return stateVersion;
    }
}
