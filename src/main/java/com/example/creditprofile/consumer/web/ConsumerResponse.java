package com.example.creditprofile.consumer.web;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record ConsumerResponse(
    UUID id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Instant createdAt
) {}
