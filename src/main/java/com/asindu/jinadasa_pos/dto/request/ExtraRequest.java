package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ExtraRequest(
        @NotBlank(message = "Enter a name") @Size(max = 60, message = "Use 60 characters or fewer") String name,
        @NotNull(message = "Enter a price") @Positive(message = "Must be more than 0")
        @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal price,
        @NotNull(message = "Choose a status") Boolean active) {
}
