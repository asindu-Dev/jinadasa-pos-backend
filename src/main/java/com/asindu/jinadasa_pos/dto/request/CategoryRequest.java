package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

public record CategoryRequest(
        @NotBlank(message = "Enter a name") @Size(max = 60, message = "Use 60 characters or fewer") String name,
        @NotNull(message = "Choose a status") Boolean active) {
}
