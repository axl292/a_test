package com.example.creditprofile.consumer.web;

import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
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
class ConsumerClockEndToEndTests {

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

    @Test
    @DisplayName("FR-009 NFR-008: End-to-end dateOfBirth is judged against injected Clock, not system clock")
    void FR_009_NFR_008_dateOfBirthUsesInjectedClockNotSystemClock() throws Exception {
        // 2029-06-01 is future relative to system clock (2026), but past and under-18 relative to fixed clock (2030-01-15).
        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Young",
                      "lastName": "Person",
                      "dateOfBirth": "2029-06-01"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("dateOfBirth")))
            .andExpect(jsonPath("$.errors[0].message").value("consumer must be at least 18 years old"));

        // 2030-01-15 is today relative to fixed clock -> must be a past date.
        mockMvc.perform(post("/api/v1/consumers")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "firstName": "Today",
                      "lastName": "Person",
                      "dateOfBirth": "2030-01-15"
                    }
                    """))
            .andExpect(status().isBadRequest())
            .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
            .andExpect(jsonPath("$.errors[*].field", hasItem("dateOfBirth")))
            .andExpect(jsonPath("$.errors[0].message").value("must be a past date"));
    }
}
