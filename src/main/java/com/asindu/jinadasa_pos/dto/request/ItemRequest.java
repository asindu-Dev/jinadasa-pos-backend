package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public record ItemRequest(
        @NotBlank(message = "Enter a name") @Size(max = 100, message = "Use 100 characters or fewer") String name,
        @NotNull(message = "Choose a category") Long categoryId,
        @NotNull(message = "Choose a status") Boolean active,
        @NotNull(message = "Choose if a full portion can be ordered") Boolean fullPortion,
        @NotNull(message = "Choose if the variant is chosen in the order") Boolean chooseInOrder,
        @NotEmpty(message = "Add at least one variant") List<@Valid @NotNull VariantRequest> variants,
        @NotNull(message = "Choose the extras") Set<@NotNull Long> extraIds) {

    /** A missing id adds a new variant. */
    public record VariantRequest(
            Long id,
            @NotBlank(message = "Enter a name") @Size(max = 60, message = "Use 60 characters or fewer") String name,
            @NotNull(message = "Enter a price") @Positive(message = "Must be more than 0")
            @Digits(integer = 8, fraction = 2, message = "Use up to 2 decimal places") BigDecimal price,
            @NotNull(message = "Choose a status") Boolean active) {
    }
}
