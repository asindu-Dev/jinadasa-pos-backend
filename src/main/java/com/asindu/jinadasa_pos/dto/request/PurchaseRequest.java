package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record PurchaseRequest(
        @NotNull(message = "Choose an ingredient") Long ingredientId,
        @NotNull(message = "Enter a quantity") @Positive(message = "Must be more than 0")
        @Digits(integer = 9, fraction = 3, message = "Use up to 3 decimal places") BigDecimal quantity,
        @NotNull(message = "Enter the total price") @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal totalPrice,
        @NotNull(message = "Choose a date") LocalDate purchaseDate,
        @Size(max = 100, message = "Use 100 characters or fewer") String supplier,
        @Size(max = 255, message = "Use 255 characters or fewer") String note) {
}
