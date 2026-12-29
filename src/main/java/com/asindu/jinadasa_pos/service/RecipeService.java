package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.RecipeRequest;
import com.asindu.jinadasa_pos.dto.response.RecipeResponse;

public interface RecipeService {
    RecipeResponse getForVariant(Long variantId);

    RecipeResponse saveForVariant(Long variantId, RecipeRequest request);

    RecipeResponse getForExtra(Long extraId);

    RecipeResponse saveForExtra(Long extraId, RecipeRequest request);
}
