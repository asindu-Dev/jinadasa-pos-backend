package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.ItemService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/variants/{id}/image")
@RequiredArgsConstructor
public class VariantImageController {
    private final ItemService service;

    @GetMapping
    ResponseEntity<byte[]> image(@PathVariable Long id) {
        ImageFile image = service.getVariantImage(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.data());
    }

    @OwnerOnly
    @PutMapping(consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    ItemResponse.Variant saveImage(@PathVariable Long id, @RequestBody byte[] data) {
        return service.saveVariantImage(id, data);
    }

    @OwnerOnly
    @DeleteMapping
    ItemResponse.Variant deleteImage(@PathVariable Long id) {
        return service.deleteVariantImage(id);
    }
}
