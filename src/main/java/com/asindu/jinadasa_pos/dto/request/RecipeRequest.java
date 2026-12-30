package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;

/** Quantities are in g, ml or pieces. An empty list removes the recipe. */
public record RecipeRequest(@NotNull(message = "Enter the ingredients") List<@Valid @NotNull Line> lines) {
    public record Line(
            @NotNull(message = "Choose an ingredient") Long ingredientId,
            @NotNull(message = "Enter a quantity") @Positive(message = "Must be more than 0")
            @Digits(integer = 9, fraction = 3, message = "Use up to 3 decimal places") BigDecimal quantity) {
    }
}
