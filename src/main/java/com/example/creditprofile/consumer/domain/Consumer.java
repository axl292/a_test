package com.example.creditprofile.consumer.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

public record Consumer(
    UUID id,
    String firstName,
    String lastName,
    LocalDate dateOfBirth,
    Instant createdAt
) {}
