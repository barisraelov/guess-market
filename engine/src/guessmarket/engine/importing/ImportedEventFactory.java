package guessmarket.engine.importing;

import guessmarket.dto.EventKindDTO;
import guessmarket.engine.exception.EventImportException;
import guessmarket.engine.importing.PreparedEventImportDTO.PreparedImportedEvent;
import guessmarket.engine.model.CommissionType;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.LmsrEvent;
import guessmarket.engine.model.OrderBookEvent;
import guessmarket.engine.pricing.LmsrPricingEngine;

import java.util.List;

final class ImportedEventFactory {

    private ImportedEventFactory() {
    }

    static GuessEvent build(int eventId, PreparedImportedEvent spec) {
        CommissionType commissionType = CommissionType.fromDto(spec.getCommissionType());
        if (commissionType == null) {
            throw new EventImportException("event \"" + spec.getName() + "\" has an unknown commission type");
        }
        List<String> options = List.of(spec.getOptionOne(), spec.getOptionTwo());
        if (spec.getKind() == EventKindDTO.LMSR) {
            return new LmsrEvent(eventId, spec.getName(), spec.getDescription(), spec.getCommissionPercent(),
                    commissionType, options, new LmsrPricingEngine(spec.getLiquidityB()));
        }
        if (spec.getKind() != EventKindDTO.ORDER_BOOK) {
            throw new EventImportException("event \"" + spec.getName() + "\" has an unknown trading method");
        }
        return new OrderBookEvent(eventId, spec.getName(), spec.getDescription(), spec.getCommissionPercent(),
                commissionType, options, spec.getInitialInvestment(), spec.getBaseValue(),
                spec.isMintingAllowed());
    }
}