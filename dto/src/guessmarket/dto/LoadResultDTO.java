package guessmarket.dto;

import java.io.Serializable;

/**
 * Reports a successful load: which file was taken in, how many events it contributed and
 * how much subsidy the market maker injected in order to open them.
 */
public final class LoadResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String filePath;
    private final int eventsLoaded;
    private final double totalSubsidyInvested;

    public LoadResultDTO(String filePath, int eventsLoaded, double totalSubsidyInvested) {
        this.filePath = filePath;
        this.eventsLoaded = eventsLoaded;
        this.totalSubsidyInvested = totalSubsidyInvested;
    }

    public String getFilePath() {
        return filePath;
    }

    public int getEventsLoaded() {
        return eventsLoaded;
    }

    public double getTotalSubsidyInvested() {
        return totalSubsidyInvested;
    }
}
