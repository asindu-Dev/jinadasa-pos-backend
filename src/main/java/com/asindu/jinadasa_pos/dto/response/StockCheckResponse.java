package com.asindu.jinadasa_pos.dto.response;

import java.util.List;

/** Names only, because cashiers must not see quantities or costs. */
public record StockCheckResponse(List<String> shortIngredients) {
}
