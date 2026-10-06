package guessmarket.dto;

import java.io.Serializable;
import java.util.List;

/**
 * One participant in an event: name, holdings, and the net cash flow so far.
 */
public final class ParticipantDTO implements Serializable {

    private static final long serialVersionUID = 1L;

    private String userName;
    private List<HoldingDTO> holdings;
    private long cashInCents;
    private long cashOutCents;
    private long netCashFlowCents;
    private boolean marketMaker;

    public ParticipantDTO() {
    }

    public ParticipantDTO(String userName,
                          List<HoldingDTO> holdings,
                          long cashInCents,
                          long cashOutCents,
                          long netCashFlowCents,
                          boolean marketMaker) {
        this.userName = userName;
        this.holdings = DtoLists.copy(holdings);
        this.cashInCents = cashInCents;
        this.cashOutCents = cashOutCents;
        this.netCashFlowCents = netCashFlowCents;
        this.marketMaker = marketMaker;
    }

    public String getUserName() {
        return userName;
    }

    public List<HoldingDTO> getHoldings() {
        return DtoLists.view(holdings);
    }

    public long getCashInCents() {
        return cashInCents;
    }

    public long getCashOutCents() {
        return cashOutCents;
    }

    public long getNetCashFlowCents() {
        return netCashFlowCents;
    }

    public boolean isMarketMaker() {
        return marketMaker;
    }
}
