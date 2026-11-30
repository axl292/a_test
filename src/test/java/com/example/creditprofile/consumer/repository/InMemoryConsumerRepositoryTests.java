package com.example.creditprofile.consumer.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.creditprofile.consumer.domain.Consumer;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class InMemoryConsumerRepositoryTests {

    private InMemoryConsumerRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryConsumerRepository();
    }

    @Test
    @DisplayName("P1-FR-01 P1-FR-02: save persists consumer and findById retrieves it")
    void P1_FR_01_P1_FR_02_saveAndFindById() {
        UUID id = UUID.fromString("00000000-0000-0000-0000-000000000001");
        Consumer consumer = new Consumer(
            id,
            "Ada",
            "Lovelace",
            LocalDate.of(1985, 12, 10),
            Instant.parse("2026-11-30T17:55:00Z")
        );

        Consumer saved = repository.save(consumer);
        Optional<Consumer> found = repository.findById(id);

        assertThat(saved).isEqualTo(consumer);
        assertThat(found).contains(consumer);
    }

    @Test
    @DisplayName("P1-FR-02: findById returns empty Optional for unknown id")
    void P1_FR_02_findByIdUnknownReturnsEmpty() {
        Optional<Consumer> found = repository.findById(UUID.fromString("00000000-0000-0000-0000-000000000999"));

        assertThat(found).isEmpty();
    }

    @Test
    @DisplayName("P1-FR-03 EC-014: findAll returns empty list when no consumers exist")
    void P1_FR_03_EC_014_findAllWhenEmptyReturnsEmptyList() {
        assertThat(repository.findAll()).isEmpty();
    }

    @Test
    @DisplayName("P1-FR-03 AS-02 NFR-002: findAll returns consumers in insertion order")
    void P1_FR_03_AS_02_findAllPreservesInsertionOrder() {
        Consumer first = new Consumer(
            UUID.fromString("00000000-0000-0000-0000-000000000001"),
            "Ada",
            "Lovelace",
            LocalDate.of(1985, 12, 10),
            Instant.parse("2026-11-30T17:55:00Z")
        );
        Consumer second = new Consumer(
            UUID.fromString("00000000-0000-0000-0000-000000000002"),
            "Grace",
            "Hopper",
            LocalDate.of(1980, 1, 15),
            Instant.parse("2026-11-30T17:56:00Z")
        );

        repository.save(first);
        repository.save(second);

        List<Consumer> all = repository.findAll();

        assertThat(all).containsExactly(first, second);
    }
}
