package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.PurchaseRequest;
import com.asindu.jinadasa_pos.dto.response.PurchaseResponse;
import com.asindu.jinadasa_pos.entity.Ingredient;
import com.asindu.jinadasa_pos.entity.Purchase;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.StockMapper;
import com.asindu.jinadasa_pos.repository.IngredientRepository;
import com.asindu.jinadasa_pos.repository.PurchaseRepository;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.service.PurchaseService;
import com.asindu.jinadasa_pos.service.StockService;
import com.asindu.jinadasa_pos.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class PurchaseServiceImpl implements PurchaseService {
    private final PurchaseRepository purchases;
    private final IngredientRepository ingredients;
    private final UserRepository users;
    private final StockService stock;
    private final StockMapper mapper;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public List<PurchaseResponse> list() {
        return purchases.findTop200ByOrderByPurchaseDateDescIdDesc().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public PurchaseResponse create(PurchaseRequest request, AuthUser user) {
        if (request.purchaseDate().isAfter(LocalDate.now(clock))) {
            throw new BusinessRuleException("The purchase date cannot be in the future.");
        }
        Ingredient ingredient = ingredients.findByIdForUpdate(request.ingredientId())
                .orElseThrow(() -> new ResourceNotFoundException("Ingredient"));
        if (!ingredient.isActive()) {
            throw new BusinessRuleException("This ingredient is inactive.");
        }
        Purchase purchase = new Purchase();
        purchase.setIngredient(ingredient);
        purchase.setQuantity(request.quantity());
        purchase.setTotalPrice(request.totalPrice());
        purchase.setPurchaseDate(request.purchaseDate());
        purchase.setSupplier(TextUtil.optional(request.supplier()));
        purchase.setNote(TextUtil.optional(request.note()));
        purchase.setUser(users.getReferenceById(user.id()));
        purchase.setCreatedAt(LocalDateTime.now(clock));
        purchases.save(purchase);
        stock.addPurchase(purchase);
        return mapper.toResponse(purchase);
    }
}
