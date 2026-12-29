package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.ItemRequest;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/items")
@RequiredArgsConstructor
public class ItemController {
    private final ItemService service;

    @GetMapping
    List<ItemResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    ItemResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @OwnerOnly
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ItemResponse create(@Valid @RequestBody ItemRequest request) {
        return service.create(request);
    }

    @OwnerOnly
    @PutMapping("/{id}")
    ItemResponse update(@PathVariable Long id, @Valid @RequestBody ItemRequest request) {
        return service.update(id, request);
    }
}
