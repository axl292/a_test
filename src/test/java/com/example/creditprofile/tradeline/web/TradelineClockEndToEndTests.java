package com.example.creditprofile.tradeline.web;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.creditprofile.consumer.domain.Consumer;
import com.example.creditprofile.consumer.repository.ConsumerRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest
@AutoConfigureMockMvc
class TradelineClockEndToEndTests {

    @TestConfiguration
    static class FixedClockConfig {
        @Bean
        @Primary
        Clock testClock() {
            return Clock.fixed(Instant.parse("2030-01-15T12:00:00Z"), ZoneOffset.UTC);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ConsumerRepository consumerRepository;

    @Test
    @DisplayName("FR-010 NFR-008: End-to-end openedDate is judged against injected Clock, not system clock")
    void FR_010_NFR_008_openedDateUsesInjectedClockNotSystemClock() throws Exception {
        UUID consumerId = UUID.randomUUID();
        consumerRepository.save(new Consumer(
            consumerId,
            "Ada",
            "Lovelace",
            LocalDate.of(1985, 12, 10),
            Instant.parse("2030-01-15T12:00:00Z")
        ));

        // 2029-06-01 is in the future relative to system clock (2026), but in the past relative to fixed clock (2030-01-15).
        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "openedDate": "2029-06-01"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.openedDate").value("2029-06-01"));

        // 2030-01-16 is future relative to fixed clock (2030-01-15) -> 400 with field openedDate even for unknown consumer.
        UUID unknownConsumer = UUID.fromString("00000000-0000-0000-0000-000000000999");
        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", unknownConsumer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "openedDate": "2030-01-16"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("openedDate")));

        // CREDIT_CARD with null creditLimit -> 400 with field creditLimit even for unknown consumer.
        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", unknownConsumer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "CREDIT_CARD",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "creditLimit": null,
                      "openedDate": "2029-06-01"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("creditLimit")));
    }
}
