package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.CancelOrderRequest;
import com.asindu.jinadasa_pos.dto.request.CreateOrderRequest;
import com.asindu.jinadasa_pos.dto.request.StockCheckRequest;
import com.asindu.jinadasa_pos.dto.response.OrderDetails;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.dto.response.PageResponse;
import com.asindu.jinadasa_pos.dto.response.StockCheckResponse;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.CurrentUser;
import com.asindu.jinadasa_pos.security.OwnerOnly;
import com.asindu.jinadasa_pos.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService service;

    @PostMapping("/check-stock")
    StockCheckResponse checkStock(@Valid @RequestBody StockCheckRequest request) {
        return service.checkStock(request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    OrderDetails create(@Valid @RequestBody CreateOrderRequest request, @CurrentUser AuthUser user) {
        return service.create(request, user);
    }

    @GetMapping
    PageResponse<OrderSummaryResponse> search(@RequestParam(required = false) LocalDate date,
                                              @RequestParam(defaultValue = "") String search,
                                              @RequestParam(defaultValue = "0") int page) {
        return service.search(date, search, page);
    }

    @GetMapping("/{id}")
    OrderDetails get(@PathVariable Long id, @CurrentUser AuthUser user) {
        return service.get(id, user);
    }

    @OwnerOnly
    @PostMapping("/{id}/cancel")
    OrderDetails cancel(@PathVariable Long id, @Valid @RequestBody CancelOrderRequest request, @CurrentUser AuthUser user) {
        return service.cancel(id, request, user);
    }
}
