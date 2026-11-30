package com.example.creditprofile.tradeline.web;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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
class TradelineOwnershipIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @Test
    @DisplayName("P1-FR-06 FR-006 FR-013 AC-6 EC-005 EC-007: Wrong consumer and unknown tradeline return byte-identical 404 bodies")
    void P1_FR_06_wrongConsumerAndUnknownTradelineReturnByteIdentical404Bodies() throws Exception {
        String consumerALocation = mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "dateOfBirth": "1985-12-10"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getHeader("Location");
        assertThat(consumerALocation).isNotNull();
        String consumerAId = consumerALocation.substring(consumerALocation.lastIndexOf('/') + 1);

        String consumerBLocation = mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Grace",
                      "lastName": "Hopper",
                      "dateOfBirth": "1980-01-15"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getHeader("Location");
        assertThat(consumerBLocation).isNotNull();
        String consumerBId = consumerBLocation.substring(consumerBLocation.lastIndexOf('/') + 1);

        String tradelineALocation = mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerAId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "CREDIT_CARD",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "creditLimit": 1000.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isCreated())
            .andReturn()
            .getResponse()
            .getHeader("Location");
        assertThat(tradelineALocation).isNotNull();
        String tradelineAId = tradelineALocation.substring(tradelineALocation.lastIndexOf('/') + 1);

        String unknownTradelineId = UUID.randomUUID().toString();

        MvcResult wrongConsumerResult = mockMvc.perform(
                get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerBId, tradelineAId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value("Tradeline not found"))
            .andExpect(content().string(not(containsString(consumerAId))))
            .andExpect(content().string(not(containsString(consumerBId))))
            .andExpect(content().string(not(containsString(tradelineAId))))
            .andReturn();

        MvcResult unknownTradelineResult = mockMvc.perform(
                get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerAId, unknownTradelineId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value("Tradeline not found"))
            .andExpect(content().string(not(containsString(consumerAId))))
            .andExpect(content().string(not(containsString(unknownTradelineId))))
            .andReturn();

        assertThat(wrongConsumerResult.getResponse().getContentAsByteArray())
            .isEqualTo(unknownTradelineResult.getResponse().getContentAsByteArray());
    }
}
