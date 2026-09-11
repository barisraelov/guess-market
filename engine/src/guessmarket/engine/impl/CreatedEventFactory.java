package guessmarket.engine.impl;

import guessmarket.dto.CommissionTypeDTO;
import guessmarket.dto.CreateEventRequest;
import guessmarket.dto.EventKindDTO;
import guessmarket.engine.exception.EventCreationException;
import guessmarket.engine.model.CommissionType;
import guessmarket.engine.model.GuessEvent;
import guessmarket.engine.model.LmsrEvent;
import guessmarket.engine.model.Names;
import guessmarket.engine.model.OrderBookEvent;
import guessmarket.engine.pricing.LmsrPricingEngine;

import java.util.List;

final class CreatedEventFactory {

    private CreatedEventFactory() {
    }

    static GuessEvent build(int eventId, CreateEventRequest request) {
        String name = Names.display(request.getName());
        String description = Names.display(request.getDescription());
        String optionOne = Names.display(request.getOptionOne());
        String optionTwo = Names.display(request.getOptionTwo());
        if (name.isEmpty()) {
            throw new EventCreationException("the name is empty");
        }
        if (description.isEmpty()) {
            throw new EventCreationException("the description is empty");
        }
        if (optionOne.isEmpty() || optionTwo.isEmpty()) {
            throw new EventCreationException("both options must have a name");
        }
        if (optionOne.equalsIgnoreCase(optionTwo)) {
            throw new EventCreationException("the two options cannot have the same name");
        }
        if (request.getCommissionPercent() < 0 || request.getCommissionPercent() > 90) {
            throw new EventCreationException("the commission must be a whole number between 0 and 90");
        }
        CommissionType commissionType = CommissionType.fromDto(request.getCommissionType());
        if (commissionType == null) {
            throw new EventCreationException("choose on-purchase or on-close commission");
        }
        List<String> options = List.of(optionOne, optionTwo);
        if (request.getKind() == EventKindDTO.LMSR) {
            if (request.getLiquidityB() <= 0) {
                throw new EventCreationException("the LMSR liquidity b must be a positive whole number");
            }
            return new LmsrEvent(eventId, name, description, request.getCommissionPercent(), commissionType,
                    options, new LmsrPricingEngine(request.getLiquidityB()));
        }
        if (request.getKind() != EventKindDTO.ORDER_BOOK) {
            throw new EventCreationException("choose LMSR or Order Book");
        }
        if (request.getInitialInvestment() < 0) {
            throw new EventCreationException("the initial investment must be zero or a positive whole number");
        }
        if (request.getBaseValue() <= 0) {
            throw new EventCreationException("the base value d must be a positive whole number");
        }
        return new OrderBookEvent(eventId, name, description, request.getCommissionPercent(), commissionType,
                options, request.getInitialInvestment(), request.getBaseValue(), request.isMintingAllowed());
    }
}
