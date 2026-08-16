package guessmarket.engine.model;

import guessmarket.engine.exception.EventNotFoundException;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Everything currently loaded into the system: the events themselves plus a note of where
 * they came from.
 *
 * <p>Loading a new file builds a whole new instance rather than mutating this one, which
 * is what makes "a bad file never disturbs what is already loaded" true by construction.</p>
 */
public class GuessMarketSystem implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String sourceFilePath;
    private final List<GuessEvent> events;

    public GuessMarketSystem(String sourceFilePath, List<GuessEvent> events) {
        this.sourceFilePath = sourceFilePath;
        this.events = new ArrayList<>(events);
    }

    public String getSourceFilePath() {
        return sourceFilePath;
    }

    public List<GuessEvent> getEvents() {
        return Collections.unmodifiableList(events);
    }

    public List<GuessEvent> getActiveEvents() {
        List<GuessEvent> active = new ArrayList<>();
        for (GuessEvent event : events) {
            if (event.isActive()) {
                active.add(event);
            }
        }
        return Collections.unmodifiableList(active);
    }

    public GuessEvent findById(int eventId) {
        for (GuessEvent event : events) {
            if (event.getId() == eventId) {
                return event;
            }
        }
        throw new EventNotFoundException(eventId);
    }

    /** The total the market maker put up in order to open every event in this system. */
    public double getTotalSubsidyInvested() {
        double total = 0.0;
        for (GuessEvent event : events) {
            total += event.getAccount().getInitialSubsidy();
        }
        return total;
    }

    public int getEventCount() {
        return events.size();
    }
}
