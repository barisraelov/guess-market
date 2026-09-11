package guessmarket.dto;

import java.io.Serializable;

/**
 * Reports a successful load of a system details file.
 *
 * <p>Events are loaded still unopened, so no subsidy has been paid yet. The figure that
 * used to mean "total subsidy invested" is therefore always zero at this point; it is kept
 * so existing callers still compile.</p>
 */
public final class LoadResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String filePath;
    private final int eventsLoaded;
    private final int usersLoaded;
    private final double totalSubsidyInvested;

    public LoadResultDTO(String filePath, int eventsLoaded, int usersLoaded) {
        this.filePath = filePath;
        this.eventsLoaded = eventsLoaded;
        this.usersLoaded = usersLoaded;
        this.totalSubsidyInvested = 0.0;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getEventsLoaded() {
        return eventsLoaded;
    }

    public int getUsersLoaded() {
        return usersLoaded;
    }

    /** Always zero at load time: events start unopened. */
    public double getTotalSubsidyInvested() {
        return totalSubsidyInvested;
    }
}
