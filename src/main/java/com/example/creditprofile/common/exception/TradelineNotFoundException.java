package com.example.creditprofile.common.exception;

import java.util.UUID;

public class TradelineNotFoundException extends RuntimeException {

    private final UUID consumerId;
    private final UUID tradelineId;

    public TradelineNotFoundException(UUID consumerId, UUID tradelineId) {
        super("Tradeline not found");
        this.consumerId = consumerId;
        this.tradelineId = tradelineId;
    }

    public UUID getConsumerId() {
        return consumerId;
    }

    public UUID getTradelineId() {
        return tradelineId;
    }
}
