package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.CustomerRequest;
import com.asindu.jinadasa_pos.dto.response.CustomerDetailsResponse;
import com.asindu.jinadasa_pos.dto.response.CustomerResponse;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.service.CustomerService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
public class CustomerController {
    private final CustomerService service;

    @GetMapping
    List<CustomerResponse> search(@RequestParam(defaultValue = "") String search) {
        return service.search(search);
    }

    @GetMapping("/{id}")
    CustomerDetailsResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @GetMapping("/{id}/orders")
    List<OrderSummaryResponse> orders(@PathVariable Long id) {
        return service.orders(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    CustomerResponse create(@Valid @RequestBody CustomerRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    CustomerResponse update(@PathVariable Long id, @Valid @RequestBody CustomerRequest request) {
        return service.update(id, request);
    }
}
