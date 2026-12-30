package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.StockAdjustmentRequest;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.CurrentUser;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@OwnerOnly
@RestController
@RequestMapping("/api/stock-adjustments")
@RequiredArgsConstructor
public class StockAdjustmentController {
    private final StockService service;

    @PostMapping
    IngredientResponse adjust(@Valid @RequestBody StockAdjustmentRequest request, @CurrentUser AuthUser user) {
        return service.adjust(request, user);
    }
}
