package com.asindu.jinadasa_pos.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.util.List;

public record StockCheckRequest(
        @NotEmpty(message = "Add at least one dish") @Size(max = 100, message = "Use 100 lines or fewer")
        List<@Valid @NotNull OrderLineRequest> lines) {
}
