package com.example.creditprofile.consumer.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.not;
import static org.mockito.ArgumentMatchers.any;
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
import com.example.creditprofile.common.web.GlobalExceptionHandler;
import com.example.creditprofile.consumer.service.ConsumerService;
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

@WebMvcTest(controllers = ConsumerController.class)
@Import(GlobalExceptionHandler.class)
class ConsumerControllerWebMvcTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ConsumerService consumerService;

    @Test
    @DisplayName("P1-FR-01 P1-FR-07 AC-1 AS-06: POST /api/v1/consumers returns 201, Location header, and UTC createdAt")
    void P1_FR_01_P1_FR_07_createConsumerReturns201AndLocation() throws Exception {
        UUID generatedId = UUID.fromString("6f1c2b8e-3c1d-4d0e-9a52-0f2f4b1f7a10");
        ConsumerResponse response = new ConsumerResponse(
            generatedId,
            "Ada",
            "Lovelace",
            LocalDate.of(1985, 12, 10),
            Instant.parse("2026-11-30T17:55:00Z")
        );
        given(consumerService.createConsumer(any(CreateConsumerRequest.class))).willReturn(response);

        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "dateOfBirth": "1985-12-10"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(header().string("Location", "/api/v1/consumers/" + generatedId))
            .andExpect(jsonPath("$.id").value(generatedId.toString()))
            .andExpect(jsonPath("$.firstName").value("Ada"))
            .andExpect(jsonPath("$.lastName").value("Lovelace"))
            .andExpect(jsonPath("$.dateOfBirth").value("1985-12-10"))
            .andExpect(jsonPath("$.createdAt").value("2026-11-30T17:55:00Z"));
    }

    @Test
    @DisplayName("P1-FR-07 NFR-004 AS-08: POST /api/v1/consumers ignores client-supplied id and extra PII fields")
    void P1_FR_07_NFR_004_createConsumerIgnoresClientIdAndExtraPii() throws Exception {
        UUID serverId = UUID.fromString("6f1c2b8e-3c1d-4d0e-9a52-0f2f4b1f7a10");
        given(consumerService.createConsumer(any(CreateConsumerRequest.class)))
            .willReturn(new ConsumerResponse(
                serverId,
                "Ada",
                "Lovelace",
                LocalDate.of(1985, 12, 10),
                Instant.parse("2026-11-30T17:55:00Z")
            ));

        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "id": "11111111-1111-1111-1111-111111111111",
                      "createdAt": "2000-01-01T00:00:00Z",
                      "ssn": "000-00-0000",
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "dateOfBirth": "1985-12-10"
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.id").value(serverId.toString()))
            .andExpect(jsonPath("$.ssn").doesNotExist());
    }

    @Test
    @DisplayName("P1-FR-02: GET /api/v1/consumers/{consumerId} returns 200 when consumer exists")
    void P1_FR_02_getConsumerReturns200() throws Exception {
        UUID id = UUID.fromString("6f1c2b8e-3c1d-4d0e-9a52-0f2f4b1f7a10");
        given(consumerService.getConsumer(id)).willReturn(
            new ConsumerResponse(id, "Ada", "Lovelace", LocalDate.of(1985, 12, 10), Instant.parse("2026-11-30T17:55:00Z"))
        );

        mockMvc.perform(get("/api/v1/consumers/{consumerId}", id))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(id.toString()))
            .andExpect(jsonPath("$.firstName").value("Ada"))
            .andExpect(jsonPath("$.lastName").value("Lovelace"));
    }

    @Test
    @DisplayName("P1-FR-02 NFR-001: GET /api/v1/consumers/{consumerId} returns 404 problem+json when unknown")
    void P1_FR_02_getUnknownConsumerReturns404ProblemDetail() throws Exception {
        UUID unknownId = UUID.fromString("00000000-0000-0000-0000-000000000999");
        given(consumerService.getConsumer(unknownId)).willThrow(new ConsumerNotFoundException(unknownId));

        mockMvc.perform(get("/api/v1/consumers/{consumerId}", unknownId))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    @DisplayName("AS-03 NFR-001: GET /api/v1/consumers/not-a-uuid returns 404 problem+json")
    void AS_03_getConsumerMalformedUuidReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/api/v1/consumers/not-a-uuid"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(404));
        verifyNoInteractions(consumerService);
    }

    @Test
    @DisplayName("P1-FR-03 AS-02: GET /api/v1/consumers returns all consumers in insertion order")
    void P1_FR_03_listConsumersReturnsAllInOrder() throws Exception {
        given(consumerService.listConsumers()).willReturn(List.of(
            new ConsumerResponse(UUID.fromString("00000000-0000-0000-0000-000000000001"), "Ada", "Lovelace",
                LocalDate.of(1985, 12, 10), Instant.parse("2026-11-30T17:55:00Z")),
            new ConsumerResponse(UUID.fromString("00000000-0000-0000-0000-000000000002"), "Grace", "Hopper",
                LocalDate.of(1980, 1, 15), Instant.parse("2026-11-30T17:56:00Z"))
        ));

        mockMvc.perform(get("/api/v1/consumers"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$", hasSize(2)))
            .andExpect(jsonPath("$[0].firstName").value("Ada"))
            .andExpect(jsonPath("$[1].firstName").value("Grace"));
    }

    @Test
    @DisplayName("P1-FR-03 EC-014: GET /api/v1/consumers returns empty array when none exist")
    void P1_FR_03_EC_014_listConsumersEmptyReturnsEmptyArray() throws Exception {
        given(consumerService.listConsumers()).willReturn(List.of());

        mockMvc.perform(get("/api/v1/consumers"))
            .andExpect(status().isOk())
            .andExpect(content().json("[]"));
    }

    @Test
    @DisplayName("FR-009 FR-012 AC-2 EC-001 NFR-005: Future dateOfBirth returns 400 problem+json without value echo")
    void AC_2_FR_009_futureDateOfBirthReturns400WithoutValueEcho() throws Exception {
        given(consumerService.createConsumer(any(CreateConsumerRequest.class)))
            .willThrow(new DomainValidationException("dateOfBirth", "must be a past date"));

        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "Lovelace",
                      "dateOfBirth": "2027-01-01"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[0].field").value("dateOfBirth"))
            .andExpect(jsonPath("$.errors[0].message").value("must be a past date"))
            .andExpect(content().string(not(containsString("2027-01-01"))));
    }

    @Test
    @DisplayName("FR-009 EC-008 NFR-005: Under-18 dateOfBirth from service returns 400 problem+json without value echo")
    void FR_009_EC_008_under18Returns400WithoutValueEcho() throws Exception {
        given(consumerService.createConsumer(any(CreateConsumerRequest.class)))
            .willThrow(new DomainValidationException("dateOfBirth", "consumer must be at least 18 years old"));

        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Young",
                      "lastName": "Person",
                      "dateOfBirth": "2008-12-01"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[0].field").value("dateOfBirth"))
            .andExpect(content().string(not(containsString("2008-12-01"))));
    }

    @Test
    @DisplayName("FR-009 FR-012 EC-012 NFR-005: Blank firstName and over-50-char lastName return 400 without value echo")
    void FR_009_EC_012_blankOrOverLengthNamesReturn400() throws Exception {
        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "   ",
                      "lastName": "Lovelace",
                      "dateOfBirth": "1985-12-10"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("firstName")));

        String fiftyOneChars = "A".repeat(51);
        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Ada",
                      "lastName": "%s",
                      "dateOfBirth": "1985-12-10"
                    }
                    """.formatted(fiftyOneChars)))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("lastName")))
            .andExpect(content().string(not(containsString(fiftyOneChars))));

        verifyNoInteractions(consumerService);
    }

    @Test
    @DisplayName("NFR-001 NFR-005 AS-07: Malformed JSON body returns 400 problem+json without echoing content")
    void AS_07_malformedJsonReturns400WithoutEcho() throws Exception {
        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(content().string(not(containsString("{invalid-json"))));

        verifyNoInteractions(consumerService);
    }
}
