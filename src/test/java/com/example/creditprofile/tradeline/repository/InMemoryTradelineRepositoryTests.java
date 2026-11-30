package com.example.creditprofile.tradeline.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.creditprofile.tradeline.domain.AccountType;
import com.example.creditprofile.tradeline.domain.Tradeline;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InMemoryTradelineRepositoryTests {

    private InMemoryTradelineRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryTradelineRepository();
    }

    @Test
    @DisplayName("P1-FR-04 P1-FR-05 AS-02 NFR-002: save and findByConsumerId isolate consumers and preserve insertion order")
    void P1_FR_04_P1_FR_05_saveAndFindByConsumerIdIsolationAndOrder() {
        UUID consumerA = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID consumerB = UUID.fromString("00000000-0000-0000-0000-000000000002");

        Tradeline t1 = new Tradeline(
            UUID.fromString("00000000-0000-0000-0000-000000000101"),
            consumerA,
            "Bank One",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15),
            Instant.parse("2026-11-30T17:55:00Z")
        );
        Tradeline t2 = new Tradeline(
            UUID.fromString("00000000-0000-0000-0000-000000000102"),
            consumerA,
            "Bank Two",
            AccountType.AUTO_LOAN,
            "9999",
            new BigDecimal("12000.00"),
            null,
            LocalDate.of(2022, 5, 1),
            Instant.parse("2026-11-30T17:56:00Z")
        );
        Tradeline tOther = new Tradeline(
            UUID.fromString("00000000-0000-0000-0000-000000000103"),
            consumerB,
            "Other Bank",
            AccountType.MORTGAGE,
            "1234",
            new BigDecimal("200000.00"),
            null,
            LocalDate.of(2019, 1, 10),
            Instant.parse("2026-11-30T17:57:00Z")
        );

        repository.save(t1);
        repository.save(tOther);
        repository.save(t2);

        List<Tradeline> consumerATradelines = repository.findByConsumerId(consumerA);
        assertThat(consumerATradelines).containsExactly(t1, t2);
        assertThat(repository.findByConsumerId(consumerB)).containsExactly(tOther);
    }

    @Test
    @DisplayName("P1-FR-05 EC-015: findByConsumerId returns empty list when consumer has no tradelines")
    void P1_FR_05_EC_015_findByConsumerIdEmpty() {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        assertThat(repository.findByConsumerId(consumerId)).isEmpty();
    }

    @Test
    @DisplayName("P1-FR-06 EC-005: findByConsumerIdAndId returns match only for owning consumer")
    void P1_FR_06_EC_005_findByConsumerIdAndIdEnforcesOwner() {
        UUID consumerA = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID consumerB = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID tradelineId = UUID.fromString("00000000-0000-0000-0000-000000000101");

        Tradeline t1 = new Tradeline(
            tradelineId,
            consumerA,
            "Bank One",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15),
            Instant.parse("2026-11-30T17:55:00Z")
        );
        repository.save(t1);

        Optional<Tradeline> match = repository.findByConsumerIdAndId(consumerA, tradelineId);
        Optional<Tradeline> wrongOwner = repository.findByConsumerIdAndId(consumerB, tradelineId);

        assertThat(match).contains(t1);
        assertThat(wrongOwner).isEmpty();
    }
}
