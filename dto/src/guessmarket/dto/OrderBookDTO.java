package guessmarket.dto;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * The resting bids and asks of one option, plus its headline statistics.
 */
public final class OrderBookDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private final String optionName;
    private final List<OrderDTO> bids;
    private final List<OrderDTO> asks;
    private final BookStatsDTO statistics;

    public OrderBookDTO(String optionName, List<OrderDTO> bids, List<OrderDTO> asks, BookStatsDTO statistics) {
        this.optionName = optionName;
        this.bids = Collections.unmodifiableList(new ArrayList<>(bids));
        this.asks = Collections.unmodifiableList(new ArrayList<>(asks));
        this.statistics = statistics;
    }

    public String getOptionName() {
        return optionName;
    }

    public List<OrderDTO> getBids() {
        return bids;
    }

    public List<OrderDTO> getAsks() {
        return asks;
    }

    public BookStatsDTO getStatistics() {
        return statistics;
    }
}
