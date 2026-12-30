package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.UpdateSettingsRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.SettingsResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.SettingsService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/image")
    ResponseEntity<byte[]> image() {
        ImageFile image = service.getImage();
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.data());
    }

    @OwnerOnly
    @PutMapping(path = "/image", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    SettingsResponse saveImage(@RequestBody byte[] data) {
        return service.saveImage(data);
    }

    @OwnerOnly
    @DeleteMapping("/image")
    SettingsResponse deleteImage() {
        return service.deleteImage();
    }
}
