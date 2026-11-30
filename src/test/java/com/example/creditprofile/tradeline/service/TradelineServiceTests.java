package com.example.creditprofile.tradeline.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.common.exception.TradelineNotFoundException;
import com.example.creditprofile.consumer.domain.Consumer;
import com.example.creditprofile.consumer.repository.ConsumerRepository;
import com.example.creditprofile.consumer.repository.InMemoryConsumerRepository;
import com.example.creditprofile.tradeline.domain.AccountType;
import com.example.creditprofile.tradeline.domain.Tradeline;
import com.example.creditprofile.tradeline.repository.InMemoryTradelineRepository;
import com.example.creditprofile.tradeline.repository.TradelineRepository;
import com.example.creditprofile.tradeline.web.CreateTradelineRequest;
import com.example.creditprofile.tradeline.web.TradelineResponse;
import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class TradelineServiceTests {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-11-30T17:55:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

    private ConsumerRepository consumerRepository;
    private TradelineRepository tradelineRepository;
    private TradelineService service;
    private UUID consumerAId;
    private UUID consumerBId;

    @BeforeEach
    void setUp() {
        consumerRepository = new InMemoryConsumerRepository();
        tradelineRepository = new InMemoryTradelineRepository();
        service = new TradelineService(tradelineRepository, consumerRepository, FIXED_CLOCK);

        consumerAId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        consumerBId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        // Seed consumers directly via save() once repository is implemented; in Red phase this also fails as expected.
    }

    private void seedConsumers() {
        consumerRepository.save(new Consumer(
            consumerAId, "Ada", "Lovelace", LocalDate.of(1985, 12, 10), FIXED_INSTANT
        ));
        consumerRepository.save(new Consumer(
            consumerBId, "Grace", "Hopper", LocalDate.of(1980, 1, 15), FIXED_INSTANT
        ));
    }

    @Test
    @DisplayName("P1-FR-04 P1-FR-07 NFR-008: createTradeline generates UUID, binds consumerId, uses Clock UTC createdAt")
    void P1_FR_04_P1_FR_07_createTradelineGeneratesIdAndTimestamp() {
        seedConsumers();
        CreateTradelineRequest request = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15)
        );

        TradelineResponse response = service.createTradeline(consumerAId, request);

        assertThat(response.id()).isNotNull();
        assertThat(response.consumerId()).isEqualTo(consumerAId);
        assertThat(response.creditorName()).isEqualTo("Example Bank");
        assertThat(response.accountNumberLast4()).isEqualTo("4821");
        assertThat(response.createdAt()).isEqualTo(FIXED_INSTANT);
        assertThat(tradelineRepository.findByConsumerId(consumerAId)).hasSize(1);
    }

    @Test
    @DisplayName("P1-FR-04 AC-3 EC-002: createTradeline for unknown consumer throws ConsumerNotFoundException and stores nothing")
    void P1_FR_04_AC_3_unknownConsumerThrowsAndStoresNothing() {
        UUID unknownConsumer = UUID.fromString("00000000-0000-0000-0000-000000000999");
        CreateTradelineRequest request = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );

        assertThatThrownBy(() -> service.createTradeline(unknownConsumer, request))
            .isInstanceOf(ConsumerNotFoundException.class);
        assertThat(tradelineRepository.findByConsumerId(unknownConsumer)).isEmpty();
    }

    @Test
    @DisplayName("FR-010 EC-011 NFR-008 AS-05: openedDate today in UTC is accepted; future date throws DomainValidationException")
    void FR_010_EC_011_AS_05_openedDateClockBoundary() {
        seedConsumers();
        CreateTradelineRequest todayRequest = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2026, 11, 30)
        );
        TradelineResponse accepted = service.createTradeline(consumerAId, todayRequest);
        assertThat(accepted.openedDate()).isEqualTo(LocalDate.of(2026, 11, 30));

        CreateTradelineRequest futureRequest = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2026, 12, 1)
        );
        assertThatThrownBy(() -> service.createTradeline(consumerAId, futureRequest))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("openedDate");
                assertThat(dve.getMessage()).isEqualTo("must not be in the future");
            });
    }

    @Test
    @DisplayName("FR-010 CR-003 EC-009: CREDIT_CARD without creditLimit throws DomainValidationException on creditLimit")
    void FR_010_CR_003_creditCardWithoutCreditLimitThrowsDomainValidation() {
        seedConsumers();
        CreateTradelineRequest missingLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );

        assertThatThrownBy(() -> service.createTradeline(consumerAId, missingLimit))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("creditLimit");
                assertThat(dve.getMessage()).isEqualTo("must not be null for CREDIT_CARD");
            });
    }

    @Test
    @DisplayName("FR-010 FR-012: Domain validation runs before consumer lookup (400 before 404 precedence)")
    void FR_010_FR_012_domainValidationRunsBeforeConsumerLookup() {
        UUID unknownConsumer = UUID.fromString("00000000-0000-0000-0000-000000000999");

        CreateTradelineRequest missingLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThatThrownBy(() -> service.createTradeline(unknownConsumer, missingLimit))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> assertThat(((DomainValidationException) ex).getField()).isEqualTo("creditLimit"));

        CreateTradelineRequest futureOpenedDate = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2026, 12, 1)
        );
        assertThatThrownBy(() -> service.createTradeline(unknownConsumer, futureOpenedDate))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> assertThat(((DomainValidationException) ex).getField()).isEqualTo("openedDate"));

        assertThat(tradelineRepository.findByConsumerId(unknownConsumer)).isEmpty();
    }

    @Test
    @DisplayName("FR-004 AS-10: Duplicate tradelines under same consumer are allowed with distinct UUIDs")
    void FR_004_AS_10_duplicateTradelinesAllowed() {
        seedConsumers();
        CreateTradelineRequest request = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15)
        );

        TradelineResponse first = service.createTradeline(consumerAId, request);
        TradelineResponse second = service.createTradeline(consumerAId, request);

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(service.listTradelines(consumerAId)).hasSize(2);
    }

    @Test
    @DisplayName("P1-FR-05 AC-5 EC-004 EC-006: listTradelines isolates by consumer and throws 404 for unknown consumer")
    void P1_FR_05_listTradelinesIsolationAndUnknownConsumer() {
        seedConsumers();
        TradelineResponse t1 = service.createTradeline(consumerAId, new CreateTradelineRequest(
            "Bank One", AccountType.AUTO_LOAN, "1111", new BigDecimal("100.00"), null, LocalDate.of(2021, 1, 1)));
        TradelineResponse t2 = service.createTradeline(consumerAId, new CreateTradelineRequest(
            "Bank Two", AccountType.AUTO_LOAN, "2222", new BigDecimal("200.00"), null, LocalDate.of(2021, 2, 1)));
        service.createTradeline(consumerBId, new CreateTradelineRequest(
            "Other Bank", AccountType.MORTGAGE, "3333", new BigDecimal("300.00"), null, LocalDate.of(2021, 3, 1)));

        assertThat(service.listTradelines(consumerAId)).containsExactly(t1, t2);

        UUID unknown = UUID.fromString("00000000-0000-0000-0000-000000000999");
        assertThatThrownBy(() -> service.listTradelines(unknown))
            .isInstanceOf(ConsumerNotFoundException.class);
    }

    @Test
    @DisplayName("P1-FR-06 AC-6 EC-005 EC-007: getTradeline enforces consumer ownership and throws TradelineNotFoundException")
    void P1_FR_06_getTradelineEnforcesOwnership() {
        seedConsumers();
        TradelineResponse t1 = service.createTradeline(consumerAId, new CreateTradelineRequest(
            "Bank One", AccountType.AUTO_LOAN, "1111", new BigDecimal("100.00"), null, LocalDate.of(2021, 1, 1)));

        assertThat(service.getTradeline(consumerAId, t1.id())).isEqualTo(t1);

        assertThatThrownBy(() -> service.getTradeline(consumerBId, t1.id()))
            .isInstanceOf(TradelineNotFoundException.class);

        UUID unknownTradeline = UUID.fromString("00000000-0000-0000-0000-000000000888");
        assertThatThrownBy(() -> service.getTradeline(consumerAId, unknownTradeline))
            .isInstanceOf(TradelineNotFoundException.class);
    }

    @Test
    @DisplayName("FR-004 NFR-002: Repository seam allows swapping TradelineRepository implementation")
    void FR_004_NFR_002_repositorySeamWorksWithAlternateImplementation() {
        ConsumerRepository altConsumerRepo = new ConsumerRepository() {
            private final Map<UUID, Consumer> store = new LinkedHashMap<>();

            @Override
            public Consumer save(Consumer consumer) {
                store.put(consumer.id(), consumer);
                return consumer;
            }

            @Override
            public Optional<Consumer> findById(UUID id) {
                return Optional.ofNullable(store.get(id));
            }

            @Override
            public List<Consumer> findAll() {
                return new ArrayList<>(store.values());
            }
        };
        TradelineRepository altTradelineRepo = new TradelineRepository() {
            private final Map<UUID, Tradeline> store = new LinkedHashMap<>();

            @Override
            public Tradeline save(Tradeline tradeline) {
                store.put(tradeline.id(), tradeline);
                return tradeline;
            }

            @Override
            public List<Tradeline> findByConsumerId(UUID consumerId) {
                return store.values().stream().filter(t -> t.consumerId().equals(consumerId)).toList();
            }

            @Override
            public Optional<Tradeline> findByConsumerIdAndId(UUID consumerId, UUID id) {
                return Optional.ofNullable(store.get(id)).filter(t -> t.consumerId().equals(consumerId));
            }
        };
        altConsumerRepo.save(new Consumer(consumerAId, "Ada", "Lovelace", LocalDate.of(1985, 12, 10), FIXED_INSTANT));
        TradelineService altService = new TradelineService(altTradelineRepo, altConsumerRepo, FIXED_CLOCK);

        TradelineResponse created = altService.createTradeline(consumerAId, new CreateTradelineRequest(
            "Example Bank", AccountType.AUTO_LOAN, "4821", new BigDecimal("500.00"), null, LocalDate.of(2020, 3, 15)));

        assertThat(altService.getTradeline(consumerAId, created.id())).isEqualTo(created);
        assertThat(altService.listTradelines(consumerAId)).containsExactly(created);
    }
}
