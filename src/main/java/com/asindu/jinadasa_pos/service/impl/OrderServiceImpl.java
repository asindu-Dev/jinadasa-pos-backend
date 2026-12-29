package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CancelOrderRequest;
import com.asindu.jinadasa_pos.dto.request.CreateOrderRequest;
import com.asindu.jinadasa_pos.dto.request.StockCheckRequest;
import com.asindu.jinadasa_pos.dto.response.OrderDetails;
import com.asindu.jinadasa_pos.dto.response.OrderSummaryResponse;
import com.asindu.jinadasa_pos.dto.response.PageResponse;
import com.asindu.jinadasa_pos.dto.response.StockCheckResponse;
import com.asindu.jinadasa_pos.entity.*;
import com.asindu.jinadasa_pos.enums.OrderStatus;
import com.asindu.jinadasa_pos.enums.PaymentMethod;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.DiscountLimitExceededException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.OrderMapper;
import com.asindu.jinadasa_pos.repository.*;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.service.AuthService;
import com.asindu.jinadasa_pos.service.OrderService;
import com.asindu.jinadasa_pos.service.PricingService;
import com.asindu.jinadasa_pos.service.StockService;
import com.asindu.jinadasa_pos.util.MoneyUtil;
import com.asindu.jinadasa_pos.util.PhoneUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {
    private static final int PAGE_SIZE = 25;

    private final OrderRepository orders;
    private final CustomerRepository customers;
    private final IngredientRepository ingredients;
    private final SettingsRepository settings;
    private final BillCounterRepository billCounter;
    private final UserRepository users;
    private final OrderBuilder builder;
    private final PricingService pricing;
    private final StockService stock;
    private final AuthService auth;
    private final OrderMapper mapper;
    private final TransactionTemplate transaction;
    private final Clock clock;

    @Override
    @Transactional(readOnly = true)
    public StockCheckResponse checkStock(StockCheckRequest request) {
        Map<Long, BigDecimal> needs = OrderBuilder.totalNeeds(builder.build(request.lines()));
        return new StockCheckResponse(ingredients.findAllById(needs.keySet()).stream()
                .filter(i -> i.getQuantity().compareTo(needs.get(i.getId())) < 0)
                .map(Ingredient::getName).sorted().toList());
    }

    // Not @Transactional: if two identical requests arrive together, the second must roll back
    // completely before it can read the order saved by the first.
    @Override
    public OrderDetails create(CreateOrderRequest request, AuthUser user) {
        return findSaved(request, user).orElseGet(() -> {
            try {
                return transaction.execute(status -> save(request, user));
            } catch (DataIntegrityViolationException e) {
                return findSaved(request, user).orElseThrow(() -> e);
            }
        });
    }

    private Optional<OrderDetails> findSaved(CreateOrderRequest request, AuthUser user) {
        return transaction.execute(status -> orders.findByRequestKey(request.requestKey().toString())
                .map(o -> mapper.toDetails(o, user.isOwner())));
    }

    private OrderDetails save(CreateOrderRequest request, AuthUser user) {
        List<OrderBuilder.Draft> drafts = builder.build(request.lines());
        Order order = new Order();
        order.setRequestKey(request.requestKey().toString());
        order.setOrderType(request.orderType());
        order.setCustomer(customer(request.customerId()));
        order.setUser(users.getReferenceById(user.id()));
        order.setSubtotal(drafts.stream().map(d -> d.line().getLineAmount()).reduce(BigDecimal.ZERO, BigDecimal::add));
        applyDiscount(order, request, user);
        order.setTotal(order.getSubtotal().subtract(order.getDiscountAmount()));
        if (order.getTotal().compareTo(request.expectedTotal()) != 0) {
            throw new BusinessRuleException("PRICE_CHANGED", "Prices have changed. The new total is "
                    + MoneyUtil.format(order.getTotal()) + ". Check the order and try again.");
        }
        applyPayment(order, request);

        // Locks come last and always in the same order: ingredients by ID, then the bill counter.
        Map<Long, BigDecimal> needs = OrderBuilder.totalNeeds(drafts);
        Map<Long, Ingredient> locked = stock.lock(needs.keySet());
        addLines(order, drafts, locked);
        BillCounter counter = billCounter.lock(BillCounter.ONLY_ID);
        order.setBillNumber(counter.next());
        order.setCompletedAt(LocalDateTime.now(clock));
        orders.save(order);
        stock.sell(order, needs, locked);
        return mapper.toDetails(order, user.isOwner());
    }

    private Customer customer(Long id) {
        if (id == null) {
            return null;
        }
        return customers.findById(id).filter(Customer::isActive).orElseThrow(() -> new ResourceNotFoundException("Customer"));
    }

    private void applyDiscount(Order order, CreateOrderRequest request, AuthUser user) {
        CreateOrderRequest.Discount discount = request.discount();
        if (discount == null || discount.value().signum() == 0) {
            return;
        }
        BigDecimal amount = pricing.discountAmount(order.getSubtotal(), discount.type(), discount.value());
        BigDecimal limit = settings.findById(Settings.ONLY_ID).orElseThrow().getCashierDiscountLimit();
        if (!user.isOwner() && pricing.isAboveLimit(order.getSubtotal(), amount, limit)) {
            CreateOrderRequest.OwnerApproval approval = request.ownerApproval();
            if (approval == null) {
                throw new DiscountLimitExceededException(limit);
            }
            order.setDiscountApprovedBy(auth.approveAsOwner(approval.username(), approval.password()));
        }
        order.setDiscountType(discount.type());
        order.setDiscountValue(discount.value());
        order.setDiscountAmount(amount);
    }

    private void applyPayment(Order order, CreateOrderRequest request) {
        order.setPaymentMethod(request.paymentMethod());
        if (request.paymentMethod() == PaymentMethod.CASH) {
            BigDecimal received = request.cashReceived();
            if (received == null || received.compareTo(order.getTotal()) < 0) {
                throw new BusinessRuleException("The cash received is less than the total.");
            }
            order.setCashReceived(received);
            order.setChangeAmount(received.subtract(order.getTotal()));
        }
    }

    private void addLines(Order order, List<OrderBuilder.Draft> drafts, Map<Long, Ingredient> locked) {
        List<BigDecimal> net = pricing.netAmounts(
                drafts.stream().map(d -> d.line().getLineAmount()).toList(), order.getDiscountAmount());
        BigDecimal orderCost = BigDecimal.ZERO;
        for (int i = 0; i < drafts.size(); i++) {
            OrderLine line = drafts.get(i).line();
            BigDecimal cost = BigDecimal.ZERO;
            for (Map.Entry<Long, BigDecimal> need : drafts.get(i).needs().entrySet()) {
                Ingredient ingredient = locked.get(need.getKey());
                OrderLineIngredient used = new OrderLineIngredient();
                used.setOrderLine(line);
                used.setIngredient(ingredient);
                used.setQuantity(need.getValue());
                used.setUnitCost(ingredient.getAverageCost());
                line.getIngredients().add(used);
                cost = cost.add(need.getValue().multiply(ingredient.getAverageCost()));
            }
            line.setOrder(order);
            line.setLineNet(net.get(i));
            line.setLineCost(MoneyUtil.money(cost));
            order.getLines().add(line);
            orderCost = orderCost.add(line.getLineCost());
        }
        order.setCost(orderCost);
    }

    @Override
    @Transactional(readOnly = true)
    public OrderDetails get(Long id, AuthUser user) {
        return mapper.toDetails(orders.findById(id).orElseThrow(this::notFound), user.isOwner());
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<OrderSummaryResponse> search(LocalDate date, String text, int page) {
        String search = text.trim();
        Long billNumber = search.matches("\\d{1,18}") ? Long.valueOf(search) : null;
        return PageResponse.of(orders.search(date == null ? null : date.atStartOfDay(),
                date == null ? null : date.plusDays(1).atStartOfDay(), search, PhoneUtil.normalize(search), billNumber,
                PageRequest.of(Math.max(page, 0), PAGE_SIZE)).map(mapper::toSummary));
    }

    @Override
    @Transactional
    public OrderDetails cancel(Long id, CancelOrderRequest request, AuthUser user) {
        Order order = orders.findByIdForUpdate(id).orElseThrow(this::notFound);
        if (order.getStatus() == OrderStatus.CANCELLED) {
            throw new BusinessRuleException("This order is already cancelled.");
        }
        User owner = users.getReferenceById(user.id());
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelledAt(LocalDateTime.now(clock));
        order.setCancelledBy(owner);
        order.setCancelReason(request.reason().trim());
        stock.returnCancelled(order, owner);
        return mapper.toDetails(order, user.isOwner());
    }

    private ResourceNotFoundException notFound() {
        return new ResourceNotFoundException("Order");
    }
}
