package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

import java.util.List;

/** Contains no prices. The server always uses its own. */
public record OrderLineRequest(
        @NotNull(message = "Choose a dish") Long variantId,
        @NotNull(message = "Enter a quantity") @Min(value = 1, message = "Use 1 or more")
        @Max(value = 999, message = "Use 999 or fewer") Integer quantity,
        @NotNull(message = "Choose the portion") Boolean fullPortion,
        @NotNull(message = "Choose the extras") List<@Valid @NotNull ExtraRequestLine> extras) {

    public record ExtraRequestLine(
            @NotNull(message = "Choose an extra") Long extraId,
            @NotNull(message = "Enter a quantity") @Min(value = 1, message = "Use 1 or more")
            @Max(value = 20, message = "Use 20 or fewer") Integer quantityPerPortion) {
    }
}
