package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.CostCorrectionRequest;
import com.asindu.jinadasa_pos.dto.request.IngredientRequest;
import com.asindu.jinadasa_pos.dto.response.CostCorrectionResponse;
import com.asindu.jinadasa_pos.dto.response.IngredientResponse;
import com.asindu.jinadasa_pos.dto.response.StockMovementResponse;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.CurrentUser;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.IngredientService;
import com.asindu.jinadasa_pos.service.StockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OwnerOnly
@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
public class IngredientController {
    private final IngredientService service;
    private final StockService stock;

    @GetMapping
    List<IngredientResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    IngredientResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    IngredientResponse create(@Valid @RequestBody IngredientRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    IngredientResponse update(@PathVariable Long id, @Valid @RequestBody IngredientRequest request) {
        return service.update(id, request);
    }

    @GetMapping("/{id}/movements")
    List<StockMovementResponse> movements(@PathVariable Long id) {
        return service.movements(id);
    }

    @GetMapping("/{id}/cost-corrections")
    List<CostCorrectionResponse> costCorrections(@PathVariable Long id) {
        return service.costCorrections(id);
    }

    @PostMapping("/{id}/cost-correction")
    IngredientResponse correctCost(@PathVariable Long id, @Valid @RequestBody CostCorrectionRequest request,
                                   @CurrentUser AuthUser user) {
        return stock.correctCost(id, request, user);
    }
}
