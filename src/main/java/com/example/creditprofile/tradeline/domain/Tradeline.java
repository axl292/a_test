package com.example.creditprofile.tradeline.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Tradeline(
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
