package com.asindu.jinadasa_pos.dto.request;

import com.asindu.jinadasa_pos.enums.UnitType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record IngredientRequest(
        @NotBlank(message = "Enter a name") @Size(max = 100, message = "Use 100 characters or fewer") String name,
        @NotNull(message = "Choose a unit") UnitType unitType,
        @NotNull(message = "Enter a warning level") @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 9, fraction = 3, message = "Use up to 3 decimal places") BigDecimal warningLevel,
        @NotNull(message = "Choose a status") Boolean active) {
}
