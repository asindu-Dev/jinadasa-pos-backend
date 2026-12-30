package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.ExtraRequest;
import com.asindu.jinadasa_pos.dto.response.ExtraResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.ExtraService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/extras")
@RequiredArgsConstructor
public class ExtraController {
    private final ExtraService service;

    @GetMapping
    List<ExtraResponse> list() {
        return service.list();
    }

    @OwnerOnly
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ExtraResponse create(@Valid @RequestBody ExtraRequest request) {
        return service.create(request);
    }

    @OwnerOnly
    @PutMapping("/{id}")
    ExtraResponse update(@PathVariable Long id, @Valid @RequestBody ExtraRequest request) {
        return service.update(id, request);
    }
}
