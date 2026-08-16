package guessmarket.ui.console;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.dto.TradeRecordDTO;

import java.util.List;

/**
 * Renders the engine's data transfer objects as console text.
 *
 * <p>Every list the user can pick from is numbered from 1, and the number shown is the
 * one the user types back - they are never expected to retype a name.</p>
 */
public class EventPresenter {

    private static final int OPTION_NAME_COLUMN = 24;

    private final ConsoleWriter writer;

    public EventPresenter(ConsoleWriter writer) {
        this.writer = writer;
    }

    /**
     * Prints a numbered list of events with the full detail of command 2.
     */
    public void printEventList(List<EventSummaryDTO> events) {
        for (int i = 0; i < events.size(); i++) {
            printEventSummary(i + 1, events.get(i));
        }
    }

    private void printEventSummary(int listNumber, EventSummaryDTO event) {
        writer.line("[" + listNumber + "] " + event.getName());
        writer.line("     Event number : " + event.getId());
        writer.line("     Description  : " + event.getDescription());
        writer.line("     Commission   : " + event.getCommissionPercent() + "% ("
                + event.getCommissionType().getDisplayName() + ")");
        writer.line("     Options      : " + numberedOptions(event.getOptionNames()));
        writer.line("     Status       : " + event.getStatus().getDisplayName());
        writer.blankLine();
    }

    private String numberedOptions(List<String> optionNames) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < optionNames.size(); i++) {
            if (i > 0) {
                builder.append("   ");
            }
            builder.append(i + 1).append(") ").append(optionNames.get(i));
        }
        return builder.toString();
    }

    /**
     * Prints the "current state" block: what each option is worth right now and how many
     * of its shares the market has absorbed.
     */
    public void printCurrentState(EventDetailsDTO details) {
        writer.line("Current state:");
        List<OptionStateDTO> states = details.getOptionStates();
        for (int i = 0; i < states.size(); i++) {
            OptionStateDTO state = states.get(i);
            writer.line("  " + (i + 1) + ") " + Formats.padRight(state.getName(), OPTION_NAME_COLUMN)
                    + " value: " + Formats.value(state.getCurrentValue())
                    + "   shares bought: " + state.getSharesBought());
        }
    }

    /**
     * Prints everything command 3 has to show about an event.
     */
    public void printEventDetails(EventDetailsDTO details) {
        EventSummaryDTO summary = details.getSummary();
        writer.heading("Trading status of event " + summary.getId() + ": " + summary.getName());

        printCurrentState(details);
        writer.blankLine();

        writer.line("Event account balance     : " + Formats.money(details.getAccountBalance()));
        writer.line("Commission collected      : " + Formats.money(details.getTotalCommissionCollected()));
        writer.blankLine();

        // A per-trade commission column only says anything for events that charge on
        // purchase; on-close events would show a column of zeroes.
        boolean chargesPerTrade = summary.getCommissionType() == CommissionTypeDTO.ON_PURCHASE
                && summary.getCommissionPercent() > 0;
        printTradeHistory(details.getTradeHistoryLatestFirst(), chargesPerTrade);

        if (details.isClosed()) {
            printClosedSummary(details);
        }
    }

    private void printTradeHistory(List<TradeRecordDTO> trades, boolean showCommissionColumn) {
        if (trades.isEmpty()) {
            writer.line("Trade history             : no trades have been made in this event yet.");
            return;
        }

        writer.line("Trade history (most recent first):");
        for (TradeRecordDTO trade : trades) {
            StringBuilder row = new StringBuilder();
            row.append("  #").append(trade.getSequenceNumber()).append("  ")
                    .append(Formats.padRight(trade.getOptionName(), OPTION_NAME_COLUMN))
                    .append(" shares: ").append(Formats.padRight(String.valueOf(trade.getQuantity()), 8))
                    .append(" price paid: ").append(Formats.money(trade.getSharesCost()));
            if (showCommissionColumn) {
                row.append("   commission: ").append(Formats.money(trade.getCommissionPaid()));
            }
            writer.line(row.toString());
        }
    }

    private void printClosedSummary(EventDetailsDTO details) {
        writer.blankLine();
        writer.line("This event is closed. The winning option is: " + details.getWinningOptionName());
        writer.line("Total shares bought per option:");
        List<OptionStateDTO> states = details.getOptionStates();
        for (int i = 0; i < states.size(); i++) {
            OptionStateDTO state = states.get(i);
            String marker = state.getName().equals(details.getWinningOptionName()) ? "  <-- winner" : "";
            writer.line("  " + (i + 1) + ") " + Formats.padRight(state.getName(), OPTION_NAME_COLUMN)
                    + state.getSharesBought() + marker);
        }
        writer.line("Market maker result for this event: "
                + Formats.signedMoney(details.getMarketMakerNetResult())
                + " (relative to the subsidy it invested)");
    }
}
