package com.example.creditprofile.tradeline.repository;

import com.example.creditprofile.tradeline.domain.Tradeline;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** Phase 1 in-memory, insertion-ordered tradeline store (AS-02); replaced by a JPA adapter in Phase 3. */
@Repository
public class InMemoryTradelineRepository implements TradelineRepository {

    private final Map<UUID, Tradeline> store = Collections.synchronizedMap(new LinkedHashMap<>());

    @Override
    public Tradeline save(Tradeline tradeline) {
        store.put(tradeline.id(), tradeline);
        return tradeline;
    }

    @Override
    public List<Tradeline> findByConsumerId(UUID consumerId) {
        synchronized (store) {
            return store.values().stream()
                .filter(tradeline -> tradeline.consumerId().equals(consumerId))
                .toList();
        }
    }

    @Override
    public Optional<Tradeline> findByConsumerIdAndId(UUID consumerId, UUID id) {
        return Optional.ofNullable(store.get(id))
            .filter(tradeline -> tradeline.consumerId().equals(consumerId));
    }
}
