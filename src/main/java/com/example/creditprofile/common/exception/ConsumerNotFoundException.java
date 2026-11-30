package com.example.creditprofile.common.exception;

import java.util.UUID;

public class ConsumerNotFoundException extends RuntimeException {

    private final UUID consumerId;

    public ConsumerNotFoundException(UUID consumerId) {
        super("Consumer not found");
        this.consumerId = consumerId;
    }

    public UUID getConsumerId() {
        return consumerId;
    }
}
