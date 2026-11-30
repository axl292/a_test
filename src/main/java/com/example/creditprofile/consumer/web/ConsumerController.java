package com.example.creditprofile.consumer.web;

import com.example.creditprofile.consumer.service.ConsumerService;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/** REST endpoints for consumers under {@code /api/v1/consumers} (P1-FR-01, P1-FR-02, P1-FR-03). */
@RestController
@RequestMapping("/api/v1/consumers")
public class ConsumerController {

    private final ConsumerService consumerService;

    public ConsumerController(ConsumerService consumerService) {
        this.consumerService = consumerService;
    }

    @PostMapping
    public ResponseEntity<ConsumerResponse> createConsumer(@Valid @RequestBody CreateConsumerRequest request) {
        ConsumerResponse created = consumerService.createConsumer(request);
        return ResponseEntity.created(URI.create("/api/v1/consumers/" + created.id())).body(created);
    }

    @GetMapping
    public ResponseEntity<List<ConsumerResponse>> listConsumers() {
        return ResponseEntity.ok(consumerService.listConsumers());
    }

    @GetMapping("/{consumerId}")
    public ResponseEntity<ConsumerResponse> getConsumer(@PathVariable UUID consumerId) {
        return ResponseEntity.ok(consumerService.getConsumer(consumerId));
    }
}
