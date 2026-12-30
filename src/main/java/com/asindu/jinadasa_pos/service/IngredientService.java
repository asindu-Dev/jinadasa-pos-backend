package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.IngredientRequest;
import com.asindu.jinadasa_pos.dto.response.CostCorrectionResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.StockMovementResponse;

import java.util.List;

public interface IngredientService {
    List<IngredientResponse> list();

    IngredientResponse get(Long id);

    IngredientResponse create(IngredientRequest request);

    IngredientResponse update(Long id, IngredientRequest request);

    /** The latest 200 movements, newest first. */
    List<StockMovementResponse> movements(Long id);

    List<CostCorrectionResponse> costCorrections(Long id);
}
