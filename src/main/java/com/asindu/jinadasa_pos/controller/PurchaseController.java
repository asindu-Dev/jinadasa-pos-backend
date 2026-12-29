package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.PurchaseRequest;
import com.asindu.jinadasa_pos.dto.response.PurchaseResponse;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.CurrentUser;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.PurchaseService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@OwnerOnly
@RestController
@RequestMapping("/api/purchases")
@RequiredArgsConstructor
public class PurchaseController {
    private final PurchaseService service;

    @GetMapping
    List<PurchaseResponse> list() {
        return service.list();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    PurchaseResponse create(@Valid @RequestBody PurchaseRequest request, @CurrentUser AuthUser user) {
        return service.create(request, user);
    }
}
