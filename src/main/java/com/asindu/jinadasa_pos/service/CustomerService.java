package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CustomerRequest;
import com.asindu.jinadasa_pos.dto.response.CustomerDetailsResponse;
import com.asindu.jinadasa_pos.dto.response.CustomerResponse;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;

import java.util.List;

public interface CustomerService {
    /** Up to 100 customers whose name or phone contains the text. */
    List<CustomerResponse> search(String text);

    CustomerDetailsResponse get(Long id);

    List<OrderSummaryResponse> orders(Long id);

    CustomerResponse create(CustomerRequest request);

    CustomerResponse update(Long id, CustomerRequest request);
}
