package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.ItemRequest;
import com.asindu.jinadasa_pos.dto.response.ImageFile;
import com.asindu.jinadasa_pos.dto.response.ItemResponse;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.ItemService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/{id}/image")
    ResponseEntity<byte[]> image(@PathVariable Long id) {
        ImageFile image = service.getImage(id);
        return ResponseEntity.ok().contentType(MediaType.parseMediaType(image.contentType())).body(image.data());
    }

    @OwnerOnly
    @PutMapping(path = "/{id}/image", consumes = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    ItemResponse saveImage(@PathVariable Long id, @RequestBody byte[] data) {
        return service.saveImage(id, data);
    }

    @OwnerOnly
    @DeleteMapping("/{id}/image")
    ItemResponse deleteImage(@PathVariable Long id) {
        return service.deleteImage(id);
    }
}
