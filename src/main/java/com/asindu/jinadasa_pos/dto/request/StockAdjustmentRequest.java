package com.asindu.jinadasa_pos.dto.request;

import com.asindu.jinadasa_pos.enums.AdjustmentType;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;

/** For WASTE, quantity is the amount removed. For COUNT, it is the amount really in the store. */
public record StockAdjustmentRequest(
        @NotNull(message = "Choose an ingredient") Long ingredientId,
        @NotNull(message = "Choose waste or stock count") AdjustmentType type,
        @NotNull(message = "Enter a quantity") @PositiveOrZero(message = "Cannot be less than 0")
        @Digits(integer = 9, fraction = 3, message = "Use up to 3 decimal places") BigDecimal quantity,
        @NotBlank(message = "Enter a reason") @Size(max = 255, message = "Use 255 characters or fewer") String reason) {
}
