package com.example.creditprofile.tradeline.web;

import com.example.creditprofile.tradeline.service.TradelineService;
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

/**
 * REST endpoints for a consumer's tradelines under {@code /api/v1/consumers/{consumerId}/tradelines}
 * (P1-FR-04, P1-FR-05, P1-FR-06).
 */
@RestController
@RequestMapping("/api/v1/consumers/{consumerId}/tradelines")
public class TradelineController {

    private final TradelineService tradelineService;

    public TradelineController(TradelineService tradelineService) {
        this.tradelineService = tradelineService;
    }

    @PostMapping
    public ResponseEntity<TradelineResponse> createTradeline(
        @PathVariable UUID consumerId,
        @Valid @RequestBody CreateTradelineRequest request
    ) {
        TradelineResponse created = tradelineService.createTradeline(consumerId, request);
        URI location = URI.create("/api/v1/consumers/" + consumerId + "/tradelines/" + created.id());
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public ResponseEntity<List<TradelineResponse>> listTradelines(@PathVariable UUID consumerId) {
        return ResponseEntity.ok(tradelineService.listTradelines(consumerId));
    }

    @GetMapping("/{tradelineId}")
    public ResponseEntity<TradelineResponse> getTradeline(
        @PathVariable UUID consumerId,
        @PathVariable UUID tradelineId
    ) {
        return ResponseEntity.ok(tradelineService.getTradeline(consumerId, tradelineId));
    }
}
