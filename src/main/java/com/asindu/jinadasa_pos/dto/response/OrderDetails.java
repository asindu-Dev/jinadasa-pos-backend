package com.asindu.jinadasa_pos.dto.response;

/** Either the cashier version of an order, or the owner version with costs. */
public sealed interface OrderDetails permits OrderResponse, OrderOwnerResponse {
}
