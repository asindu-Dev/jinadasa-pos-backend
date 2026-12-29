package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.CustomerResponse;
import com.asindu.jinadasa_pos.entity.Customer;
import org.springframework.stereotype.Component;

@Component
public class CustomerMapper {
    public CustomerResponse toResponse(Customer c) {
        return new CustomerResponse(c.getId(), c.getName(), c.getPhone(), c.getNote(), c.isActive());
    }
}
