package com.example.creditprofile.tradeline.web;

import com.example.creditprofile.tradeline.domain.AccountType;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Request body for {@code POST /api/v1/consumers/{consumerId}/tradelines}; {@code creditLimit} is required
 * when {@code accountType} is {@code CREDIT_CARD}.
 */
public record CreateTradelineRequest(
    @NotBlank(message = "must not be blank")
    @Size(min = 1, max = 100, message = "must be between 1 and 100 characters")
    String creditorName,

    @NotNull(message = "must not be null")
    AccountType accountType,

    @NotNull(message = "must not be null")
    @Pattern(regexp = "\\d{4}", message = "must be exactly 4 digits")
    String accountNumberLast4,

    @NotNull(message = "must not be null")
    @DecimalMin(value = "0.00", inclusive = true, message = "must be 0 or greater")
    @Digits(integer = 15, fraction = 2, message = "must have at most 2 decimal places") // [AS-09]
    BigDecimal balance,

    @DecimalMin(value = "0.00", inclusive = false, message = "must be greater than 0")
    @Digits(integer = 15, fraction = 2, message = "must have at most 2 decimal places") // [AS-09]
    BigDecimal creditLimit,

    @NotNull(message = "must not be null")
    @PastOrPresent(message = "must not be in the future")
    LocalDate openedDate
) {
    /** Cross-field rule (CR-003): creditLimit is required when accountType is CREDIT_CARD. */
    @AssertTrue(message = "must not be null for CREDIT_CARD")
    public boolean isCreditLimitValidForAccountType() {
        return accountType != AccountType.CREDIT_CARD || creditLimit != null;
    }
}
