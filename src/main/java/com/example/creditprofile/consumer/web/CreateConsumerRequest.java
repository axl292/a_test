package com.example.creditprofile.consumer.web;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Size;
import java.time.LocalDate;

/** Request body for {@code POST /api/v1/consumers}; field rules follow the Credit Profile API contract. */
public record CreateConsumerRequest(
    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 50, message = "must be between 1 and 50 characters")
    String firstName,

    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 50, message = "must be between 1 and 50 characters")
    String lastName,

    @NotNull(message = "must not be null")
    @Past(message = "must be a past date")
    LocalDate dateOfBirth
) {}
