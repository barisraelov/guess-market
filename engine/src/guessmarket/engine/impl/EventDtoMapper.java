package guessmarket.engine.impl;

import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.dto.TradeRecordDTO;
import guessmarket.engine.model.EventOption;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.TradeRecord;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Copies engine objects into data transfer objects.
 *
 * <p>The copy goes all the way down - options and trades become DTOs too - so that no
 * reference to a live engine object can ever escape to a caller and be used to change
 * state behind the engine's back.</p>
 */
class EventDtoMapper {

    EventSummaryDTO toSummary(GuessEvent event) {
        List<String> optionNames = new ArrayList<>();
        for (EventOption option : event.getOptions()) {
            optionNames.add(option.getName());
        }

        return new EventSummaryDTO(
                event.getId(),
                event.getName(),
                event.getDescription(),
                event.getCommissionPercent(),
                event.getCommissionType().toDTO(),
                optionNames,
                event.getStatus().toDTO());
    }

    List<EventSummaryDTO> toSummaries(List<GuessEvent> events) {
        List<EventSummaryDTO> summaries = new ArrayList<>();
        for (GuessEvent event : events) {
            summaries.add(toSummary(event));
        }
        return Collections.unmodifiableList(summaries);
    }

    EventDetailsDTO toDetails(GuessEvent event) {
        List<OptionStateDTO> optionStates = new ArrayList<>();
        double[] values = event.getOptionValues();
        List<EventOption> options = event.getOptions();
        for (int i = 0; i < options.size(); i++) {
            EventOption option = options.get(i);
            optionStates.add(new OptionStateDTO(option.getName(), values[i], option.getSharesBought()));
        }

        List<TradeRecordDTO> trades = new ArrayList<>();
        for (TradeRecord trade : event.getTradesLatestFirst()) {
            trades.add(new TradeRecordDTO(
                    trade.getSequenceNumber(),
                    trade.getOptionName(),
                    trade.getQuantity(),
                    trade.getSharesCost(),
                    trade.getCommissionPaid()));
        }

        EventOption winner = event.getWinningOption();

        return new EventDetailsDTO(
                toSummary(event),
                optionStates,
                event.getAccount().getBalance(),
                event.getAccount().getTotalCommissionCollected(),
                trades,
                winner == null ? null : winner.getName(),
                event.getAccount().getMarketMakerNetResult());
    }
}
