package com.asindu.jinadasa_pos.dto.response;

import java.math.BigDecimal;
import java.util.List;

/** Sent to cashiers too, so it must never contain costs. */
public record ItemResponse(Long id, String name, boolean active, boolean fullPortion, boolean chooseInOrder, String imageVersion,
                           CategoryResponse category, List<Variant> variants, List<ExtraResponse> extras) {
    public record Variant(Long id, String name, BigDecimal price, boolean active, boolean hasRecipe, String imageVersion) {
    }
}
