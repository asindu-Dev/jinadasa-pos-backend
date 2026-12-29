package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CancelOrderRequest;
import com.asindu.jinadasa_pos.dto.request.CreateOrderRequest;
import com.asindu.jinadasa_pos.dto.request.StockCheckRequest;
import com.asindu.jinadasa_pos.dto.response.OrderDetails;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.dto.response.PageResponse;
import com.asindu.jinadasa_pos.dto.response.StockCheckResponse;
import com.asindu.jinadasa_pos.security.AuthUser;

import java.time.LocalDate;

public interface OrderService {
    StockCheckResponse checkStock(StockCheckRequest request);

    /** Completes an order. The same request key always returns the same order. */
    OrderDetails create(CreateOrderRequest request, AuthUser user);

    OrderDetails get(Long id, AuthUser user);

    /** Finds orders by date, bill number, customer name or phone. Both values are optional. */
    PageResponse<OrderSummaryResponse> search(LocalDate date, String text, int page);

    OrderDetails cancel(Long id, CancelOrderRequest request, AuthUser user);
}
