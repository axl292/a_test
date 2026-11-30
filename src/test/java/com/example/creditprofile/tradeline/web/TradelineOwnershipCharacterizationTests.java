package com.example.creditprofile.tradeline.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.creditprofile.consumer.domain.Consumer;
import com.example.creditprofile.consumer.repository.InMemoryConsumerRepository;
import com.example.creditprofile.tradeline.domain.AccountType;
import com.example.creditprofile.tradeline.domain.Tradeline;
import com.example.creditprofile.tradeline.repository.InMemoryTradelineRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
class TradelineOwnershipCharacterizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private InMemoryConsumerRepository consumerRepository;

    @Autowired
    private InMemoryTradelineRepository tradelineRepository;

    @Test
    @DisplayName("P1-FR-06 AC-6: Wrong consumer and unknown tradeline return identical 404 bodies without echoing IDs")
    void P1_FR_06_AC_6_wrongConsumerAndUnknownTradelineReturnIdentical404Bodies() throws Exception {
        Instant now = Instant.parse("2026-11-30T17:55:00Z");
        UUID consumerA = UUID.randomUUID();
        UUID consumerB = UUID.randomUUID();
        UUID tradelineId = UUID.randomUUID();
        UUID unknownTradelineId = UUID.randomUUID();

        consumerRepository.save(new Consumer(consumerA, "Ada", "Lovelace", LocalDate.of(1985, 12, 10), now));
        consumerRepository.save(new Consumer(consumerB, "Grace", "Hopper", LocalDate.of(1980, 1, 15), now));
        tradelineRepository.save(new Tradeline(
            tradelineId,
            consumerA,
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15),
            now
        ));

        MvcResult wrongConsumerResult = mockMvc.perform(
                get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerB, tradelineId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andReturn();

        MvcResult unknownTradelineResult = mockMvc.perform(
                get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerA, unknownTradelineId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andReturn();

        String wrongConsumerBody = wrongConsumerResult.getResponse().getContentAsString();
        String unknownTradelineBody = unknownTradelineResult.getResponse().getContentAsString();

        assertThat(wrongConsumerBody).isEqualTo(unknownTradelineBody);
        assertThat(wrongConsumerResult.getResponse().getContentType())
            .isEqualTo(unknownTradelineResult.getResponse().getContentType());
        assertThat(wrongConsumerBody)
            .doesNotContain(consumerA.toString())
            .doesNotContain(consumerB.toString())
            .doesNotContain(tradelineId.toString())
            .doesNotContain(unknownTradelineId.toString());
    }
}
