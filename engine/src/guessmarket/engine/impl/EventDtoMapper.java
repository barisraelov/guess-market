package guessmarket.engine.impl;

import guessmarket.dto.AccountEntryDTO;
import guessmarket.dto.BookStatsDTO;
import guessmarket.dto.EventDetailsDTO;
import guessmarket.dto.EventSummaryDTO;
import guessmarket.dto.ExecutionLineDTO;
import guessmarket.dto.HoldingDTO;
import guessmarket.dto.OptionStateDTO;
import guessmarket.dto.OrderBookDTO;
import guessmarket.dto.OrderDTO;
import guessmarket.dto.ParticipantDTO;
import guessmarket.dto.TradeDTO;
import guessmarket.dto.UserEventInvolvementDTO;
import guessmarket.dto.UserSummaryDTO;
import guessmarket.engine.model.AccountEntry;
import guessmarket.engine.model.BookStatistics;
import guessmarket.engine.model.EventOption;
import guessmarket.engine.model.EventParticipation;
import guessmarket.engine.model.EventStatus;
import guessmarket.engine.model.ExecutionLine;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.LmsrEvent;
import guessmarket.engine.model.OptionHolding;
import guessmarket.engine.model.Order;
import guessmarket.engine.model.OrderBook;
import guessmarket.engine.model.OrderBookEvent;
import guessmarket.engine.model.TradeRecord;
import guessmarket.engine.model.User;
import guessmarket.engine.money.Cents;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Copies engine objects into data transfer objects so that no live engine object can ever
 * escape to a caller.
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
                event.getKind().toDTO(),
                event.getCommissionPercent(),
                event.getCommissionType().toDTO(),
                optionNames,
                event.getStatus().toDTO(),
                event.getAccount().getBalanceCents(),
                event.getMarketMakerName());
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
        double[] values = optionValues(event);
        List<EventOption> options = event.getOptions();
        for (int i = 0; i < options.size(); i++) {
            EventOption option = options.get(i);
            optionStates.add(new OptionStateDTO(option.getName(), values[i], option.getSharesBought()));
        }

        List<TradeDTO> trades = new ArrayList<>();
        for (TradeRecord trade : event.getTradesLatestFirst()) {
            trades.add(toTrade(trade));
        }

        List<OrderBookDTO> books = new ArrayList<>();
        if (event instanceof OrderBookEvent orderBookEvent) {
            for (int i = 0; i < options.size(); i++) {
                books.add(toOrderBook(orderBookEvent, i));
            }
        }

        List<ParticipantDTO> participants = new ArrayList<>();
        for (EventParticipation participation : event.getParticipations()) {
            participants.add(toParticipant(event, participation));
        }

        EventOption winner = event.getWinningOption();
        long liquidity = 0L;
        long openingInvestment = event.getOpeningCostCents();
        boolean mintingAllowed = false;
        if (event instanceof LmsrEvent lmsrEvent) {
            liquidity = lmsrEvent.getLiquidity();
        }
        if (event instanceof OrderBookEvent orderBookEvent) {
            mintingAllowed = orderBookEvent.isMintingAllowed();
        }
        EventParticipation marketMaker = event.getMarketMakerName() == null
                ? null
                : event.findParticipation(event.getMarketMakerName());
        long marketMakerNet = marketMaker == null ? 0L : marketMaker.getNetCashFlowCents();

        return new EventDetailsDTO(
                toSummary(event),
                optionStates,
                event.getAccount().getBalanceCents(),
                event.getAccount().getCommissionCollectedCents(),
                trades,
                books,
                participants,
                winner == null ? null : winner.getName(),
                liquidity,
                event.getPayoutPerWinningShareCents(),
                openingInvestment,
                mintingAllowed,
                marketMakerNet);
    }

    UserSummaryDTO toUserSummary(User user) {
        return new UserSummaryDTO(
                user.getName(),
                user.getCashCents(),
                user.getInitialCashCents(),
                user.isBlocked(),
                user.isMarketMaker(),
                user.getMarketMakerEventIds().size());
    }

    List<AccountEntryDTO> toLedger(User user) {
        List<AccountEntryDTO> entries = new ArrayList<>();
        for (AccountEntry entry : user.getLedger()) {
            entries.add(new AccountEntryDTO(entry.getSequenceNumber(), entry.getReason(),
                    entry.getAmountCents(), entry.getBalanceAfterCents()));
        }
        return entries;
    }

    UserEventInvolvementDTO toInvolvement(GuessEvent event, User user) {
        EventParticipation participation = event.findParticipation(user.getName());
        List<HoldingDTO> holdings = holdingsFor(event, participation);
        long commissionPaid = 0L;
        long net = 0L;
        List<TradeDTO> trades = new ArrayList<>();
        if (participation != null) {
            for (int i = 0; i < participation.getOptionCount(); i++) {
                commissionPaid = Cents.plus(commissionPaid, participation.getHolding(i).getTotalCommissionCents());
            }
            net = participation.getNetCashFlowCents();
            for (TradeRecord trade : participation.getTradesLatestFirst()) {
                trades.add(toTrade(trade));
            }
        }
        EventOption winner = event.getWinningOption();
        return new UserEventInvolvementDTO(
                event.getId(),
                event.getName(),
                event.getKind().toDTO(),
                event.getStatus().toDTO(),
                user.isMarketMakerOf(event.getId()),
                holdings,
                commissionPaid,
                net,
                trades,
                winner == null ? null : winner.getName());
    }

    ExecutionLineDTO toExecution(ExecutionLine line) {
        return new ExecutionLineDTO(
                line.getKind().toDTO(),
                line.getOptionName(),
                line.isAcquiredShares(),
                line.getQuantity(),
                line.getPriceCents(),
                line.getAmountCents(),
                line.getCommissionCents(),
                line.getCounterpartyName());
    }

    private ParticipantDTO toParticipant(GuessEvent event, EventParticipation participation) {
        return new ParticipantDTO(
                participation.getUserName(),
                holdingsFor(event, participation),
                participation.getCashInCents(),
                participation.getCashOutCents(),
                participation.getNetCashFlowCents(),
                participation.getUserKey().equals(event.getMarketMakerKey()));
    }

    private List<HoldingDTO> holdingsFor(GuessEvent event, EventParticipation participation) {
        List<HoldingDTO> holdings = new ArrayList<>();
        List<EventOption> options = event.getOptions();
        boolean closed = event.getStatus() == EventStatus.CLOSED;
        for (int i = 0; i < options.size(); i++) {
            OptionHolding holding = participation == null ? null : participation.getHolding(i);
            long shares = 0L;
            long paid = 0L;
            long commission = 0L;
            if (holding != null) {
                shares = closed ? holding.getSharesAtSettlement() : holding.getShares();
                paid = holding.getTotalPaidCents();
                commission = holding.getTotalCommissionCents();
            }
            holdings.add(new HoldingDTO(
                    options.get(i).getName(),
                    shares,
                    paid,
                    commission,
                    valueOf(event, i, shares, closed)));
        }
        return holdings;
    }

    private Long valueOf(GuessEvent event, int optionIndex, long shares, boolean closed) {
        if (shares == 0L) {
            return 0L;
        }
        if (closed) {
            if (event.getWinningOptionIndex() == optionIndex) {
                return Cents.times(event.getPayoutPerWinningShareCents(), shares);
            }
            return 0L;
        }
        if (event instanceof OrderBookEvent orderBookEvent) {
            Long price = orderBookEvent.referencePriceCents(optionIndex);
            return price == null ? null : Cents.times(price, shares);
        }
        if (event instanceof LmsrEvent lmsrEvent) {
            double[] values = lmsrEvent.getOptionValues();
            return Cents.fromAmount(values[optionIndex] * shares);
        }
        return null;
    }

    private OrderBookDTO toOrderBook(OrderBookEvent event, int optionIndex) {
        OrderBook book = event.getBook(optionIndex);
        String optionName = event.getOptionName(optionIndex);
        List<OrderDTO> bids = new ArrayList<>();
        for (Order order : book.getBids()) {
            bids.add(toOrder(order, optionName));
        }
        List<OrderDTO> asks = new ArrayList<>();
        for (Order order : book.getAsks()) {
            asks.add(toOrder(order, optionName));
        }
        BookStatistics stats = book.getStatistics();
        BookStatsDTO statsDto = new BookStatsDTO(stats.getLastTradedPriceCents(), stats.getBestBidCents(),
                stats.getBestAskCents(), stats.getMidPriceCents(), stats.getSpreadCents());
        return new OrderBookDTO(optionName, bids, asks, statsDto);
    }

    private OrderDTO toOrder(Order order, String optionName) {
        return new OrderDTO(order.getId(), order.getUserName(), order.getSide().toDTO(), optionName,
                order.getRemainingQuantity(), order.getOriginalQuantity(), order.getPriceCents());
    }

    private TradeDTO toTrade(TradeRecord trade) {
        return new TradeDTO(
                trade.getSequenceNumber(),
                trade.getKind().toDTO(),
                trade.getOptionName(),
                trade.isBuy(),
                trade.getQuantity(),
                trade.getAmountCents(),
                trade.getCommissionCents(),
                trade.getPricePerShareCents(),
                trade.getCounterpartyName());
    }

    private double[] optionValues(GuessEvent event) {
        if (event instanceof LmsrEvent lmsrEvent) {
            return lmsrEvent.getOptionValues();
        }
        double[] values = new double[event.getOptionCount()];
        if (event instanceof OrderBookEvent orderBookEvent) {
            long base = orderBookEvent.getPayoutPerWinningShareCents();
            for (int i = 0; i < values.length; i++) {
                Long price = orderBookEvent.referencePriceCents(i);
                values[i] = price == null || base == 0L ? Double.NaN : price / (double) base;
            }
        }
        return values;
    }
}
