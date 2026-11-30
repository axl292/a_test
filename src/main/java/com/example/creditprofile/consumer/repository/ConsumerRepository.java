package com.example.creditprofile.consumer.repository;

import com.example.creditprofile.consumer.domain.Consumer;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ConsumerRepository {

    Consumer save(Consumer consumer);

    Optional<Consumer> findById(UUID id);

    List<Consumer> findAll();
}
