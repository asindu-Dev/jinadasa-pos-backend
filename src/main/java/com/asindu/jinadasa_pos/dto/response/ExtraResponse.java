package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;

public record ExtraResponse(Long id, String name, BigDecimal price, boolean active, boolean hasRecipe) {
}
