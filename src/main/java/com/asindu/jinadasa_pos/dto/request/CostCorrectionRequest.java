package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** The cost is for one g, ml or piece. */
public record CostCorrectionRequest(
        @NotNull(message = "Enter the cost") @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 9, fraction = 6, message = "Use up to 6 decimal places") BigDecimal newCost,
        @NotBlank(message = "Enter a reason") @Size(max = 255, message = "Use 255 characters or fewer") String reason) {
}
