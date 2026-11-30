package com.example.creditprofile.tradeline.service;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.common.exception.TradelineNotFoundException;
import com.example.creditprofile.consumer.repository.ConsumerRepository;
import com.example.creditprofile.tradeline.domain.AccountType;
import com.example.creditprofile.tradeline.domain.Tradeline;
import com.example.creditprofile.tradeline.repository.TradelineRepository;
import com.example.creditprofile.tradeline.web.CreateTradelineRequest;
import com.example.creditprofile.tradeline.web.TradelineResponse;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

/**
 * Creates and reads tradelines owned by a consumer; validates {@code creditLimit} and {@code openedDate} against
 * the injected clock before checking consumer existence, and resolves unknown owners or foreign tradelines to
 * not found.
 */
@Service
public class TradelineService {

    private static final Logger log = LoggerFactory.getLogger(TradelineService.class);

    private final TradelineRepository tradelineRepository;
    private final ConsumerRepository consumerRepository;
    private final Clock clock;

    public TradelineService(
        TradelineRepository tradelineRepository,
        ConsumerRepository consumerRepository,
        Clock clock
    ) {
        this.tradelineRepository = tradelineRepository;
        this.consumerRepository = consumerRepository;
        this.clock = clock;
    }

    public TradelineResponse createTradeline(UUID consumerId, CreateTradelineRequest request) {
        if (request.accountType() == AccountType.CREDIT_CARD && request.creditLimit() == null) {
            throw new DomainValidationException("creditLimit", "must not be null for CREDIT_CARD");
        }
        if (request.openedDate().isAfter(LocalDate.now(clock))) {
            throw new DomainValidationException("openedDate", "must not be in the future");
        }
        requireConsumerExists(consumerId);
        Tradeline tradeline = new Tradeline(
            UUID.randomUUID(),
            consumerId,
            request.creditorName(),
            request.accountType(),
            request.accountNumberLast4(),
            request.balance(),
            request.creditLimit(),
            request.openedDate(),
            clock.instant()
        );
        Tradeline saved = tradelineRepository.save(tradeline);
        log.info("Created tradeline {} for consumer {}", saved.id(), consumerId);
        return toResponse(saved);
    }

    public List<TradelineResponse> listTradelines(UUID consumerId) {
        requireConsumerExists(consumerId);
        return tradelineRepository.findByConsumerId(consumerId).stream()
            .map(TradelineService::toResponse)
            .toList();
    }

    public TradelineResponse getTradeline(UUID consumerId, UUID tradelineId) {
        return tradelineRepository.findByConsumerIdAndId(consumerId, tradelineId)
            .map(TradelineService::toResponse)
            .orElseThrow(() -> new TradelineNotFoundException(consumerId, tradelineId));
    }

    private void requireConsumerExists(UUID consumerId) {
        if (consumerRepository.findById(consumerId).isEmpty()) {
            throw new ConsumerNotFoundException(consumerId);
        }
    }

    private static TradelineResponse toResponse(Tradeline tradeline) {
        return new TradelineResponse(
            tradeline.id(),
            tradeline.consumerId(),
            tradeline.creditorName(),
            tradeline.accountType(),
            tradeline.accountNumberLast4(),
            tradeline.balance(),
            tradeline.creditLimit(),
            tradeline.openedDate(),
            tradeline.createdAt()
        );
    }
}
