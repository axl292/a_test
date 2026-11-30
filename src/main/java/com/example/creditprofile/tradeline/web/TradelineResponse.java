package com.example.creditprofile.tradeline.web;

import com.example.creditprofile.tradeline.domain.AccountType;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record TradelineResponse(
    UUID id,
    UUID consumerId,
    String creditorName,
    AccountType accountType,
    String accountNumberLast4,
    BigDecimal balance,
    BigDecimal creditLimit,
    LocalDate openedDate,
    Instant createdAt
) {}
