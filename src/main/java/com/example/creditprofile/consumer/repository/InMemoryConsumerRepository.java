package com.example.creditprofile.consumer.repository;

import com.example.creditprofile.consumer.domain.Consumer;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.springframework.stereotype.Repository;

/** Phase 1 in-memory, insertion-ordered consumer store (AS-02); replaced by a JPA adapter in Phase 3. */
@Repository
public class InMemoryConsumerRepository implements ConsumerRepository {

    private final Map<UUID, Consumer> store = Collections.synchronizedMap(new LinkedHashMap<>());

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
        synchronized (store) {
            return List.copyOf(store.values());
        }
    }
}
