package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CustomerRequest;
import com.asindu.jinadasa_pos.dto.response.CustomerDetailsResponse;
import com.asindu.jinadasa_pos.dto.response.CustomerResponse;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.entity.Customer;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.CustomerMapper;
import com.asindu.jinadasa_pos.mapper.OrderMapper;
import com.asindu.jinadasa_pos.repository.CustomerRepository;
import com.asindu.jinadasa_pos.repository.OrderRepository;
import com.asindu.jinadasa_pos.service.CustomerService;
import com.asindu.jinadasa_pos.util.PhoneUtil;
import com.asindu.jinadasa_pos.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomerServiceImpl implements CustomerService {
    private final CustomerRepository customers;
    private final OrderRepository orders;
    private final CustomerMapper mapper;
    private final OrderMapper orderMapper;

    @Override
    @Transactional(readOnly = true)
    public List<CustomerResponse> search(String text) {
        return customers.search(text.trim(), PhoneUtil.normalize(text), Limit.of(100)).stream()
                .map(mapper::toResponse).toList();
    }

    @Override
    @Transactional(readOnly = true)
    public CustomerDetailsResponse get(Long id) {
        return new CustomerDetailsResponse(mapper.toResponse(find(id)), orders.totalSpent(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<OrderSummaryResponse> orders(Long id) {
        return orders.findTop200ByCustomerIdOrderByIdDesc(id).stream().map(orderMapper::toSummary).toList();
    }

    @Override
    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        return save(new Customer(), request);
    }

    @Override
    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        return save(find(id), request);
    }

    private CustomerResponse save(Customer customer, CustomerRequest request) {
        String phone = PhoneUtil.normalize(request.phone());
        if (phone.length() < 7 || phone.length() > 15) {
            throw new BusinessRuleException("Enter a valid phone number.");
        }
        customers.findByPhone(phone).filter(other -> other != customer).ifPresent(other -> {
            throw new DuplicateResourceException("This phone number already belongs to " + other.getName() + ".");
        });
        customer.setName(request.name().trim());
        customer.setPhone(phone);
        customer.setNote(TextUtil.optional(request.note()));
        customer.setActive(request.active());
        return mapper.toResponse(customers.save(customer));
    }

    private Customer find(Long id) {
        return customers.findById(id).orElseThrow(() -> new ResourceNotFoundException("Customer"));
    }
}
