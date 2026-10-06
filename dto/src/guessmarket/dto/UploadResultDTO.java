package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * Result of a successful event-file import.
 *
 * <p>{@code originalFileName} is display-only. The server (exercise 3 stage 2) normalises
 * it to a basename; the engine does not build a {@code File} or {@code Path} from it.</p>
 */
public final class UploadResultDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String originalFileName;
    private int eventsAdded;
    private List<EventSummaryDTO> eventSummaries;

    public UploadResultDTO() {
    }

    public UploadResultDTO(String originalFileName, int eventsAdded, List<EventSummaryDTO> eventSummaries) {
        this.originalFileName = originalFileName;
        this.eventsAdded = eventsAdded;
        this.eventSummaries = DtoLists.copy(eventSummaries);
    }

    public String getOriginalFileName() {
        return originalFileName;
    }

    public int getEventsAdded() {
        return eventsAdded;
    }

    public List<EventSummaryDTO> getEventSummaries() {
        return DtoLists.view(eventSummaries);
    }
}
