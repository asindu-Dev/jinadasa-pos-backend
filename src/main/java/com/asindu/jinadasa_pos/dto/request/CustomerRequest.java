package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.*;

public record CustomerRequest(
        @NotBlank(message = "Enter a name") @Size(max = 100, message = "Use 100 characters or fewer") String name,
        @NotBlank(message = "Enter a phone number")
        @Pattern(regexp = "[+]?[0-9 ()-]{7,25}", message = "Enter a valid phone number") String phone,
        @Size(max = 255, message = "Use 255 characters or fewer") String note,
        @NotNull(message = "Choose a status") Boolean active) {
}
