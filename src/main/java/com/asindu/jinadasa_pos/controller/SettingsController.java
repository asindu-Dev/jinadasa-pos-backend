package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.UpdateSettingsRequest;
import com.asindu.jinadasa_pos.dto.response.SettingsResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/settings")
@RequiredArgsConstructor
public class SettingsController {
    private final SettingsService service;

    @GetMapping
    SettingsResponse get() {
        return service.get();
    }

    @OwnerOnly
    @PutMapping
    SettingsResponse update(@Valid @RequestBody UpdateSettingsRequest request) {
        return service.update(request);
    }
}
