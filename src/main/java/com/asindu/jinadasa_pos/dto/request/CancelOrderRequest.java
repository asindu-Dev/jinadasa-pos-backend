package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CancelOrderRequest(
        @NotBlank(message = "Enter a reason") @Size(max = 255, message = "Use 255 characters or fewer") String reason) {
}
