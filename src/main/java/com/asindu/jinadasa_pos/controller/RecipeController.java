package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.RecipeRequest;
import com.asindu.jinadasa_pos.dto.response.RecipeResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.RecipeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@OwnerOnly
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class RecipeController {
    private final RecipeService service;

    @GetMapping("/variants/{id}/recipe")
    RecipeResponse getForVariant(@PathVariable Long id) {
        return service.getForVariant(id);
    }

    @PutMapping("/variants/{id}/recipe")
    RecipeResponse saveForVariant(@PathVariable Long id, @Valid @RequestBody RecipeRequest request) {
        return service.saveForVariant(id, request);
    }

    @GetMapping("/extras/{id}/recipe")
    RecipeResponse getForExtra(@PathVariable Long id) {
        return service.getForExtra(id);
    }

    @PutMapping("/extras/{id}/recipe")
    RecipeResponse saveForExtra(@PathVariable Long id, @Valid @RequestBody RecipeRequest request) {
        return service.saveForExtra(id, request);
    }
}
