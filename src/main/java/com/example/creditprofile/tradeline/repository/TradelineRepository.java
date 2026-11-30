package com.example.creditprofile.tradeline.repository;

import com.example.creditprofile.tradeline.domain.Tradeline;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TradelineRepository {

    Tradeline save(Tradeline tradeline);

    List<Tradeline> findByConsumerId(UUID consumerId);

    Optional<Tradeline> findByConsumerIdAndId(UUID consumerId, UUID id);
}
