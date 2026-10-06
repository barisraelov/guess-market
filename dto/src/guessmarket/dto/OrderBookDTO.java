package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * The resting bids and asks of one option, plus its headline statistics.
 */
public final class OrderBookDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String optionName;
    private List<OrderDTO> bids;
    private List<OrderDTO> asks;
    private BookStatsDTO statistics;

    public OrderBookDTO() {
    }

    public OrderBookDTO(String optionName, List<OrderDTO> bids, List<OrderDTO> asks, BookStatsDTO statistics) {
        this.optionName = optionName;
        this.bids = DtoLists.copy(bids);
        this.asks = DtoLists.copy(asks);
        this.statistics = statistics;
    }

    public String getOptionName() {
        return optionName;
    }

    public List<OrderDTO> getBids() {
        return DtoLists.view(bids);
    }

    public List<OrderDTO> getAsks() {
        return DtoLists.view(asks);
    }

    public BookStatsDTO getStatistics() {
        return statistics;
    }
}
