package com.example.creditprofile.consumer.service;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.consumer.domain.Consumer;
import com.example.creditprofile.consumer.repository.ConsumerRepository;
import com.example.creditprofile.consumer.web.ConsumerResponse;
import com.example.creditprofile.consumer.web.CreateConsumerRequest;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/** Creates and reads consumers; enforces past-date and minimum-age rules against the injected UTC clock. */
@Service
public class ConsumerService {

    private static final Logger log = LoggerFactory.getLogger(ConsumerService.class);

    private static final int MINIMUM_AGE_YEARS = 18;

    private final ConsumerRepository consumerRepository;
    private final Clock clock;

    public ConsumerService(ConsumerRepository consumerRepository, Clock clock) {
        this.consumerRepository = consumerRepository;
        this.clock = clock;
    }

    public ConsumerResponse createConsumer(CreateConsumerRequest request) {
        LocalDate today = LocalDate.now(clock);
        if (!request.dateOfBirth().isBefore(today)) {
            throw new DomainValidationException("dateOfBirth", "must be a past date");
        }
        LocalDate latestAllowedDateOfBirth = today.minusYears(MINIMUM_AGE_YEARS);
        if (request.dateOfBirth().isAfter(latestAllowedDateOfBirth)) {
            throw new DomainValidationException("dateOfBirth", "consumer must be at least 18 years old");
        }
        Consumer consumer = new Consumer(
            UUID.randomUUID(),
            request.firstName(),
            request.lastName(),
            request.dateOfBirth(),
            clock.instant()
        );
        Consumer saved = consumerRepository.save(consumer);
        log.info("Created consumer {}", saved.id());
        return toResponse(saved);
    }

    public ConsumerResponse getConsumer(UUID consumerId) {
        return consumerRepository.findById(consumerId)
            .map(ConsumerService::toResponse)
            .orElseThrow(() -> new ConsumerNotFoundException(consumerId));
    }

    public List<ConsumerResponse> listConsumers() {
        return consumerRepository.findAll().stream()
            .map(ConsumerService::toResponse)
            .toList();
    }

    private static ConsumerResponse toResponse(Consumer consumer) {
        return new ConsumerResponse(
            consumer.id(),
            consumer.firstName(),
            consumer.lastName(),
            consumer.dateOfBirth(),
            consumer.createdAt()
        );
    }
}
