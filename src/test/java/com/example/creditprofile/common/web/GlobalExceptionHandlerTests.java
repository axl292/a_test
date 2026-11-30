package com.example.creditprofile.common.web;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.not;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.example.creditprofile.common.exception.ConsumerNotFoundException;
import com.example.creditprofile.common.exception.DomainValidationException;
import com.example.creditprofile.common.exception.TradelineNotFoundException;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import java.util.UUID;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@WebMvcTest(controllers = GlobalExceptionHandlerTests.StubProbeController.class)
@Import({GlobalExceptionHandler.class, GlobalExceptionHandlerTests.StubProbeController.class})
class GlobalExceptionHandlerTests {

    @Autowired
    private MockMvc mockMvc;

    @RestController
    @RequestMapping("/test-probe")
    static class StubProbeController {

        record ProbeRequest(@NotBlank(message = "must not be blank") String name) {}

        @PostMapping("/validation")
        String validate(@Valid @RequestBody ProbeRequest request) {
            return request.name();
        }

        @GetMapping("/domain-validation")
        void domainValidation() {
            throw new DomainValidationException("dateOfBirth", "consumer must be at least 18 years old");
        }

        @GetMapping("/domain-validation-credit-limit")
        void domainValidationCreditLimit() {
            throw new DomainValidationException("creditLimitValidForAccountType", "must not be null for CREDIT_CARD");
        }

        @GetMapping("/consumer-not-found/{id}")
        void consumerNotFound(@PathVariable UUID id) {
            throw new ConsumerNotFoundException(id);
        }

        @GetMapping("/tradeline-not-found/{cId}/{tId}")
        void tradelineNotFound(@PathVariable UUID cId, @PathVariable UUID tId) {
            throw new TradelineNotFoundException(cId, tId);
        }

        @GetMapping("/unexpected")
        void unexpected() {
            throw new IllegalStateException("internal secret detail");
        }
    }

    @Test
    @DisplayName("FR-012 NFR-001 NFR-005: Bean Validation failure returns 400 problem+json with errors[] and no value echo")
    void FR_012_NFR_001_NFR_005_beanValidationReturns400ProblemDetailWithoutValueEcho() throws Exception {
        mockMvc.perform(post("/test-probe/validation")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"name\":\"   \"}"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").value("Validation failed"))
            .andExpect(jsonPath("$.errors[*].field", hasItem("name")))
            .andExpect(content().string(not(containsString("   "))));
    }

    @Test
    @DisplayName("FR-012 NFR-001 NFR-005: DomainValidationException returns 400 problem+json with errors[]")
    void FR_012_NFR_001_NFR_005_domainValidationReturns400ProblemDetail() throws Exception {
        mockMvc.perform(get("/test-probe/domain-validation"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.errors[0].field").value("dateOfBirth"))
            .andExpect(jsonPath("$.errors[0].message").value("consumer must be at least 18 years old"));
    }

    @Test
    @DisplayName("NFR-001 NFR-005 AS-07: Malformed JSON returns 400 problem+json without echoing raw content")
    void NFR_001_NFR_005_AS_07_malformedJsonReturns400WithoutEcho() throws Exception {
        mockMvc.perform(post("/test-probe/validation")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{invalid-json"))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Bad Request"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(content().string(not(containsString("{invalid-json"))));
    }

    @Test
    @DisplayName("P1-FR-02 NFR-001: ConsumerNotFoundException returns 404 problem+json with about:blank")
    void P1_FR_02_NFR_001_consumerNotFoundReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/test-probe/consumer-not-found/00000000-0000-0000-0000-000000000999"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value("Consumer not found"))
            .andExpect(content().string(not(containsString("00000000-0000-0000-0000-000000000999"))));
    }

    @Test
    @DisplayName("P1-FR-06 NFR-001: TradelineNotFoundException returns 404 problem+json without revealing owner")
    void P1_FR_06_NFR_001_tradelineNotFoundReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/test-probe/tradeline-not-found/00000000-0000-0000-0000-000000000001/00000000-0000-0000-0000-000000000888"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").value("Tradeline not found"));
    }

    @Test
    @DisplayName("AS-03 NFR-001 NFR-005: Malformed UUID in path returns 404 problem+json without echoing path value")
    void AS_03_NFR_001_malformedUuidReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/test-probe/consumer-not-found/not-a-uuid"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Not Found"))
            .andExpect(jsonPath("$.status").value(404))
            .andExpect(jsonPath("$.detail").isNotEmpty())
            .andExpect(content().string(not(containsString("not-a-uuid"))));
    }

    @Test
    @DisplayName("NFR-001 NFR-005: Unhandled exception returns 500 problem+json without leaking internal details")
    void NFR_001_NFR_005_unhandledExceptionReturns500WithoutLeakingDetails() throws Exception {
        mockMvc.perform(get("/test-probe/unexpected"))
            .andExpect(status().isInternalServerError())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.title").value("Internal Server Error"))
            .andExpect(jsonPath("$.status").value(500))
            .andExpect(content().string(not(containsString("internal secret detail"))));
    }

    @Test
    @DisplayName("NFR-001: Unsupported HTTP method returns 405 problem+json with Allow header and about:blank")
    void NFR_001_unsupportedMethodReturns405ProblemDetail() throws Exception {
        mockMvc.perform(delete("/test-probe/validation"))
            .andExpect(status().isMethodNotAllowed())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(405))
            .andExpect(header().exists("Allow"));
    }

    @Test
    @DisplayName("NFR-001 NFR-005: Unsupported media type returns 415 problem+json with about:blank and no body echo")
    void NFR_001_NFR_005_unsupportedMediaTypeReturns415ProblemDetail() throws Exception {
        mockMvc.perform(post("/test-probe/validation")
                .contentType(MediaType.TEXT_PLAIN)
                .content("plain-text-secret-value"))
            .andExpect(status().isUnsupportedMediaType())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(415))
            .andExpect(content().string(not(containsString("plain-text-secret-value"))));
    }

    @Test
    @DisplayName("NFR-001 NFR-005: Missing or empty request body returns 400 problem+json with about:blank")
    void NFR_001_NFR_005_missingOrEmptyBodyReturns400ProblemDetail() throws Exception {
        mockMvc.perform(post("/test-probe/validation")
                .contentType(MediaType.APPLICATION_JSON))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").isNotEmpty());

        mockMvc.perform(post("/test-probe/validation")
                .contentType(MediaType.APPLICATION_JSON)
                .content(""))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(400))
            .andExpect(jsonPath("$.detail").isNotEmpty());
    }

    @Test
    @DisplayName("NFR-001: Unknown path returns 404 problem+json with about:blank")
    void NFR_001_unknownPathReturns404ProblemDetail() throws Exception {
        mockMvc.perform(get("/test-probe/does-not-exist"))
            .andExpect(status().isNotFound())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.type").value("about:blank"))
            .andExpect(jsonPath("$.status").value(404));
    }
}
