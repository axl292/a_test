package com.example.creditprofile.consumer.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.consumer.domain.Consumer;
import com.example.creditprofile.consumer.repository.ConsumerRepository;
import com.example.creditprofile.consumer.repository.InMemoryConsumerRepository;
import com.example.creditprofile.consumer.web.ConsumerResponse;
import com.example.creditprofile.consumer.web.CreateConsumerRequest;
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

class ConsumerServiceTests {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-11-30T17:55:00Z");
    private static final Clock FIXED_CLOCK = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

    private ConsumerRepository repository;
    private ConsumerService service;

    @BeforeEach
    void setUp() {
        repository = new InMemoryConsumerRepository();
        service = new ConsumerService(repository, FIXED_CLOCK);
    }

    @Test
    @DisplayName("P1-FR-01 P1-FR-07 NFR-008: createConsumer generates UUID, uses Clock UTC createdAt, and stores consumer")
    void P1_FR_01_P1_FR_07_createConsumerGeneratesUuidAndClockTimestamp() {
        CreateConsumerRequest request = new CreateConsumerRequest("Ada", "Lovelace", LocalDate.of(1985, 12, 10));

        ConsumerResponse response = service.createConsumer(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.firstName()).isEqualTo("Ada");
        assertThat(response.lastName()).isEqualTo("Lovelace");
        assertThat(response.dateOfBirth()).isEqualTo(LocalDate.of(1985, 12, 10));
        assertThat(response.createdAt()).isEqualTo(FIXED_INSTANT);
        assertThat(repository.findById(response.id())).isPresent();
    }

    @Test
    @DisplayName("FR-001 AS-01: Duplicate consumers with identical name and dateOfBirth are allowed with distinct UUIDs")
    void FR_001_AS_01_duplicateConsumersAllowedWithDistinctIds() {
        CreateConsumerRequest request = new CreateConsumerRequest("Ada", "Lovelace", LocalDate.of(1985, 12, 10));

        ConsumerResponse first = service.createConsumer(request);
        ConsumerResponse second = service.createConsumer(request);

        assertThat(first.id()).isNotEqualTo(second.id());
        assertThat(service.listConsumers()).hasSize(2);
    }

    @Test
    @DisplayName("FR-009 EC-008 NFR-008: Consumer younger than 18 years old throws DomainValidationException on dateOfBirth")
    void FR_009_EC_008_under18ConsumerThrowsDomainValidationException() {
        CreateConsumerRequest underage = new CreateConsumerRequest("Young", "Person", LocalDate.of(2008, 12, 1));

        assertThatThrownBy(() -> service.createConsumer(underage))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("dateOfBirth");
                assertThat(dve.getMessage()).doesNotContain("2008-12-01");
            });
    }

    @Test
    @DisplayName("FR-009 NFR-008 AS-05: Consumer on exact 18th birthday in UTC is accepted")
    void FR_009_AS_05_exact18thBirthdayInUtcAccepted() {
        Clock midnightUtcClock = Clock.fixed(Instant.parse("2026-11-30T00:05:00Z"), ZoneOffset.UTC);
        ConsumerService midnightService = new ConsumerService(repository, midnightUtcClock);
        CreateConsumerRequest exactEighteen = new CreateConsumerRequest("Eighteen", "Today", LocalDate.of(2008, 11, 30));

        ConsumerResponse response = midnightService.createConsumer(exactEighteen);

        assertThat(response.id()).isNotNull();
        assertThat(response.createdAt()).isEqualTo(Instant.parse("2026-11-30T00:05:00Z"));
    }

    @Test
    @DisplayName("P1-FR-02: getConsumer returns existing consumer or throws ConsumerNotFoundException")
    void P1_FR_02_getConsumerReturnsOrThrows() {
        ConsumerResponse created = service.createConsumer(
            new CreateConsumerRequest("Ada", "Lovelace", LocalDate.of(1985, 12, 10))
        );

        ConsumerResponse fetched = service.getConsumer(created.id());
        assertThat(fetched).isEqualTo(created);

        UUID unknownId = UUID.fromString("00000000-0000-0000-0000-000000000999");
        assertThatThrownBy(() -> service.getConsumer(unknownId))
            .isInstanceOf(ConsumerNotFoundException.class);
    }

    @Test
    @DisplayName("P1-FR-03 AS-02: listConsumers returns all consumers in insertion order")
    void P1_FR_03_AS_02_listConsumersInInsertionOrder() {
        ConsumerResponse first = service.createConsumer(
            new CreateConsumerRequest("Ada", "Lovelace", LocalDate.of(1985, 12, 10))
        );
        ConsumerResponse second = service.createConsumer(
            new CreateConsumerRequest("Grace", "Hopper", LocalDate.of(1980, 1, 15))
        );

        assertThat(service.listConsumers()).containsExactly(first, second);
    }

    @Test
    @DisplayName("FR-001 NFR-002: Repository seam allows swapping ConsumerRepository implementation")
    void FR_001_NFR_002_repositorySeamWorksWithAlternateImplementation() {
        ConsumerRepository alternateRepo = new ConsumerRepository() {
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
        ConsumerService altService = new ConsumerService(alternateRepo, FIXED_CLOCK);

        ConsumerResponse created = altService.createConsumer(
            new CreateConsumerRequest("Ada", "Lovelace", LocalDate.of(1985, 12, 10))
        );

        assertThat(altService.getConsumer(created.id())).isEqualTo(created);
        assertThat(altService.listConsumers()).containsExactly(created);
    }

    @Test
    @DisplayName("FR-009 EC-001 NFR-008: Future dateOfBirth and today dateOfBirth throw DomainValidationException with 'must be a past date'")
    void FR_009_EC_001_futureAndTodayDateOfBirthThrowMustBeAPastDate() {
        CreateConsumerRequest futureDob = new CreateConsumerRequest("Future", "Person", LocalDate.of(2026, 12, 1));
        assertThatThrownBy(() -> service.createConsumer(futureDob))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("dateOfBirth");
                assertThat(dve.getMessage()).isEqualTo("must be a past date");
            });

        CreateConsumerRequest todayDob = new CreateConsumerRequest("Today", "Person", LocalDate.of(2026, 11, 30));
        assertThatThrownBy(() -> service.createConsumer(todayDob))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("dateOfBirth");
                assertThat(dve.getMessage()).isEqualTo("must be a past date");
            });

        CreateConsumerRequest yesterdayDob = new CreateConsumerRequest("Yesterday", "Person", LocalDate.of(2026, 11, 29));
        assertThatThrownBy(() -> service.createConsumer(yesterdayDob))
            .isInstanceOf(DomainValidationException.class)
            .satisfies(ex -> {
                DomainValidationException dve = (DomainValidationException) ex;
                assertThat(dve.getField()).isEqualTo("dateOfBirth");
                assertThat(dve.getMessage()).isEqualTo("consumer must be at least 18 years old");
            });
    }
}
