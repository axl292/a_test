package com.example.creditprofile.tradeline.web;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.creditprofile.tradeline.domain.AccountType;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CreateTradelineRequestValidationTests {

    private static ValidatorFactory factory;
    private static Validator validator;

    @BeforeAll
    static void setUpValidator() {
        factory = Validation.buildDefaultValidatorFactory();
        validator = factory.getValidator();
    }

    @AfterAll
    static void tearDownValidator() {
        factory.close();
    }

    @Test
    @DisplayName("P1-FR-04 CR-003 EC-009: CREDIT_CARD requires non-null positive creditLimit")
    void P1_FR_04_CR_003_creditCardRequiresPositiveCreditLimit() {
        CreateTradelineRequest missingLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        Set<ConstraintViolation<CreateTradelineRequest>> missingViolations = validator.validate(missingLimit);
        assertThat(missingViolations).isNotEmpty();

        CreateTradelineRequest zeroLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.CREDIT_CARD,
            "4821",
            new BigDecimal("500.00"),
            new BigDecimal("0.00"),
            LocalDate.of(2020, 3, 15)
        );
        Set<ConstraintViolation<CreateTradelineRequest>> zeroViolations = validator.validate(zeroLimit);
        assertThat(zeroViolations).isNotEmpty();
    }

    @Test
    @DisplayName("FR-010 CR-003 AS-04: Non-CREDIT_CARD allows null or positive creditLimit")
    void FR_010_AS_04_nonCreditCardAllowsNullOrPositiveCreditLimit() {
        CreateTradelineRequest mortgageNullLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.MORTGAGE,
            "4821",
            new BigDecimal("200000.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(mortgageNullLimit)).isEmpty();

        CreateTradelineRequest autoWithLimit = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4821",
            new BigDecimal("5000.00"),
            new BigDecimal("15000.00"),
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(autoWithLimit)).isEmpty();
    }

    @Test
    @DisplayName("FR-010 NFR-003 EC-010: accountNumberLast4 rejects full account number and non-4-digit values")
    void FR_010_NFR_003_accountNumberLast4RejectsFullAccountNumber() {
        CreateTradelineRequest fullNumber = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "4111111111114821",
            new BigDecimal("500.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );

        Set<ConstraintViolation<CreateTradelineRequest>> violations = validator.validate(fullNumber);
        assertThat(violations).anyMatch(v -> v.getPropertyPath().toString().equals("accountNumberLast4"));
    }

    @Test
    @DisplayName("FR-010 EC-003 AS-09: balance rejects negative values and more than 2 decimal places")
    void FR_010_EC_003_AS_09_balanceRejectsNegativeAndMoreThan2Decimals() {
        CreateTradelineRequest negative = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "1234",
            new BigDecimal("-10.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(negative)).anyMatch(v -> v.getPropertyPath().toString().equals("balance"));

        CreateTradelineRequest threeDecimals = new CreateTradelineRequest(
            "Example Bank",
            AccountType.AUTO_LOAN,
            "1234",
            new BigDecimal("10.123"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(threeDecimals)).anyMatch(v -> v.getPropertyPath().toString().equals("balance"));
    }

    @Test
    @DisplayName("FR-010 EC-012: creditorName rejects blank and over-100-character values")
    void FR_010_EC_012_creditorNameRejectsBlankAndOver100Chars() {
        CreateTradelineRequest blank = new CreateTradelineRequest(
            "   ",
            AccountType.AUTO_LOAN,
            "1234",
            new BigDecimal("100.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(blank)).anyMatch(v -> v.getPropertyPath().toString().equals("creditorName"));

        CreateTradelineRequest tooLong = new CreateTradelineRequest(
            "B".repeat(101),
            AccountType.AUTO_LOAN,
            "1234",
            new BigDecimal("100.00"),
            null,
            LocalDate.of(2020, 3, 15)
        );
        assertThat(validator.validate(tooLong)).anyMatch(v -> v.getPropertyPath().toString().equals("creditorName"));
    }
}
