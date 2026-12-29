package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.CategoryRequest;
import com.asindu.jinadasa_pos.dto.response.CategoryResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.CategoryService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService service;

    @GetMapping
    List<CategoryResponse> list() {
        return service.list();
    }

    @OwnerOnly
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CategoryResponse create(@Valid @RequestBody CategoryRequest request) {
        return service.create(request);
    }

    @OwnerOnly
    @PutMapping("/{id}")
    CategoryResponse update(@PathVariable Long id, @Valid @RequestBody CategoryRequest request) {
        return service.update(id, request);
    }
}
