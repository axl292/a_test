package com.example.creditprofile.tradeline.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.common.exception.TradelineNotFoundException;
import com.example.creditprofile.common.web.GlobalExceptionHandler;
import com.example.creditprofile.tradeline.domain.AccountType;
import com.example.creditprofile.tradeline.service.TradelineService;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

@WebMvcTest(controllers = TradelineController.class)
@Import(GlobalExceptionHandler.class)
class TradelineControllerWebMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TradelineService tradelineService;

    @Test
    @DisplayName("P1-FR-04 P1-FR-07 CR-007 AS-06: POST tradeline returns 201, Location header, and no status field")
    void P1_FR_04_P1_FR_07_createTradelineReturns201AndLocation() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID tradelineId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        TradelineResponse response = new TradelineResponse(
            tradelineId,
            consumerId,
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("1000.00"),
            LocalDate.of(2020, 3, 15),
            Instant.parse("2026-11-30T17:55:00Z")
        );
        given(tradelineService.createTradeline(eq(consumerId), any(CreateTradelineRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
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
            .andExpect(header().string("Location", "/api/v1/consumers/" + consumerId + "/tradelines/" + tradelineId))
            .andExpect(jsonPath("$.id").value(tradelineId.toString()))
            .andExpect(jsonPath("$.consumerId").value(consumerId.toString()))
            .andExpect(jsonPath("$.accountNumberLast4").value("4821"))
            .andExpect(jsonPath("$.createdAt").value("2026-11-30T17:55:00Z"))
            .andExpect(jsonPath("$.status").doesNotExist());
    }

    @Test
    @DisplayName("P1-FR-04 AC-3 EC-002: POST tradeline for unknown consumer returns 404 problem+json")
    void P1_FR_04_AC_3_createTradelineUnknownConsumerReturns404() throws Exception {
        UUID unknownConsumer = UUID.fromString("00000000-0000-0000-0000-000000000999");
        given(tradelineService.createTradeline(eq(unknownConsumer), any(CreateTradelineRequest.class)))
            .willThrow(new ConsumerNotFoundException(unknownConsumer));

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", unknownConsumer)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("P1-FR-05 AC-5 EC-004: GET tradelines returns consumer's tradelines in order")
    void P1_FR_05_listTradelinesReturns200() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        given(tradelineService.listTradelines(consumerId)).willReturn(List.of(
            new TradelineResponse(
                UUID.fromString("00000000-0000-0000-0000-000000000101"),
                consumerId,
                "Bank One",
                AccountType.CREDIT_CARD,
                "4821",
                new BigDecimal("500.00"),
                new BigDecimal("1000.00"),
                LocalDate.of(2020, 3, 15),
                Instant.parse("2026-11-30T17:55:00Z")
            )
        ));

        mockMvc.perform(get("/api/v1/consumers/{consumerId}/tradelines", consumerId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(1)))
            .andExpect(jsonPath("$[0].creditorName").value("Bank One"));
    }

    @Test
    @DisplayName("P1-FR-05 EC-015: GET tradelines for consumer with none returns empty array")
    void P1_FR_05_EC_015_listTradelinesEmptyReturnsEmptyArray() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        given(tradelineService.listTradelines(consumerId)).willReturn(List.of());

        mockMvc.perform(get("/api/v1/consumers/{consumerId}/tradelines", consumerId))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("P1-FR-05 EC-006: GET tradelines for unknown consumer returns 404 problem+json")
    void P1_FR_05_EC_006_listTradelinesUnknownConsumerReturns404() throws Exception {
        UUID unknownConsumer = UUID.fromString("00000000-0000-0000-0000-000000000999");
        given(tradelineService.listTradelines(unknownConsumer)).willThrow(new ConsumerNotFoundException(unknownConsumer));

        mockMvc.perform(get("/api/v1/consumers/{consumerId}/tradelines", unknownConsumer))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    @DisplayName("P1-FR-06: GET single tradeline returns 200")
    void P1_FR_06_getTradelineReturns200() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID tradelineId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        given(tradelineService.getTradeline(consumerId, tradelineId)).willReturn(
            new TradelineResponse(
                tradelineId, consumerId, "Bank One", AccountType.AUTO_LOAN, "4821",
                new BigDecimal("500.00"), null, LocalDate.of(2020, 3, 15), Instant.parse("2026-11-30T17:55:00Z")
            )
        );

        mockMvc.perform(get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerId, tradelineId))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(tradelineId.toString()))
            .andExpect(jsonPath("$.consumerId").value(consumerId.toString()));
    }

    @Test
    @DisplayName("P1-FR-06 AC-6 EC-005 EC-007: GET tradeline under wrong consumer returns 404 identical to unknown tradeline")
    void P1_FR_06_AC_6_wrongConsumerReturns404Indistinguishable() throws Exception {
        UUID consumerB = UUID.fromString("00000000-0000-0000-0000-000000000002");
        UUID tradelineId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        given(tradelineService.getTradeline(consumerB, tradelineId))
            .willThrow(new TradelineNotFoundException(consumerB, tradelineId));

        mockMvc.perform(get("/api/v1/consumers/{consumerId}/tradelines/{tradelineId}", consumerB, tradelineId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value("Tradeline not found"));
    }

    @Test
    @DisplayName("FR-010 AC-4 EC-003 NFR-005: Negative balance returns 400 problem+json without echoing value")
    void AC_4_negativeBalanceReturns400WithoutValueEcho() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "1234",
                      "balance": -10.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("balance")))
            .andExpect(content().string(not(containsString("-10.00"))));

        verifyNoInteractions(tradelineService);
    }

    @Test
    @DisplayName("FR-010 CR-003 EC-009 TP-AS-02: CREDIT_CARD without creditLimit returns 400 with field creditLimit from service")
    void CR_003_creditCardMissingCreditLimitReturns400OnCreditLimit() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        given(tradelineService.createTradeline(eq(consumerId), any(CreateTradelineRequest.class)))
            .willThrow(new DomainValidationException("creditLimit", "must not be null for CREDIT_CARD"));

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "CREDIT_CARD",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "creditLimit": null,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("creditLimit")));
    }

    @Test
    @DisplayName("FR-010 CR-003 EC-009: CREDIT_CARD with zero creditLimit returns 400 with field creditLimit")
    void CR_003_creditCardZeroCreditLimitReturns400OnCreditLimit() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "CREDIT_CARD",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "creditLimit": 0.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("creditLimit")));

        verifyNoInteractions(tradelineService);
    }

    @Test
    @DisplayName("FR-010 EC-011 NFR-005: Future openedDate returns 400 with field openedDate without value echo")
    void FR_010_EC_011_futureOpenedDateReturns400WithoutEcho() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        given(tradelineService.createTradeline(eq(consumerId), any(CreateTradelineRequest.class)))
            .willThrow(new DomainValidationException("openedDate", "must not be in the future"));

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "openedDate": "2027-01-01"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("openedDate")))
            .andExpect(content().string(not(containsString("2027-01-01"))));
    }

    @Test
    @DisplayName("FR-010 NFR-003 EC-010 NFR-005: Full account number in accountNumberLast4 returns 400 without value echo")
    void NFR_003_EC_010_fullAccountNumberRejectedWithoutEcho() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4111111111114821",
                      "balance": 500.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("accountNumberLast4")))
            .andExpect(content().string(not(containsString("4111111111114821"))));

        verifyNoInteractions(tradelineService);
    }

    @Test
    @DisplayName("FR-010 AS-09: Balance with >2 decimal places returns 400 problem+json")
    void AS_09_balanceMoreThanTwoDecimalsReturns400() throws Exception {
        UUID consumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", consumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "1234",
                      "balance": 10.123,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("balance")));

        verifyNoInteractions(tradelineService);
    }

    @Test
    @DisplayName("P1-FR-07 NFR-003 NFR-004 AS-08: Client-supplied id, consumerId, and extra PII fields are ignored")
    void P1_FR_07_AS_08_ignoresClientIdsAndExtraPii() throws Exception {
        UUID pathConsumerId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        UUID serverTradelineId = UUID.fromString("00000000-0000-0000-0000-000000000101");
        given(tradelineService.createTradeline(eq(pathConsumerId), any(CreateTradelineRequest.class)))
            .willReturn(new TradelineResponse(
                serverTradelineId,
                pathConsumerId,
                "Example Bank",
                AccountType.AUTO_LOAN,
                "4821",
                new BigDecimal("500.00"),
                null,
                LocalDate.of(2020, 3, 15),
                Instant.parse("2026-11-30T17:55:00Z")
            ));

        mockMvc.perform(post("/api/v1/consumers/{consumerId}/tradelines", pathConsumerId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id": "11111111-1111-1111-1111-111111111111",
                      "consumerId": "22222222-2222-2222-2222-222222222222",
                      "createdAt": "2000-01-01T00:00:00Z",
                      "accountNumber": "4111111111114821",
                      "ssn": "000-00-0000",
                      "creditorName": "Example Bank",
                      "accountType": "AUTO_LOAN",
                      "accountNumberLast4": "4821",
                      "balance": 500.00,
                      "openedDate": "2020-03-15"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(serverTradelineId.toString()))
            .andExpect(jsonPath("$.consumerId").value(pathConsumerId.toString()))
            .andExpect(jsonPath("$.accountNumber").doesNotExist())
            .andExpect(jsonPath("$.ssn").doesNotExist());
    }
}
