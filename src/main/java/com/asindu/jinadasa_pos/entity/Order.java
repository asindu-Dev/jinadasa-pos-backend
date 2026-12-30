package com.asindu.jinadasa_pos.entity;

import com.asindu.jinadasa_pos.enums.DiscountType;
import com.asindu.jinadasa_pos.enums.OrderStatus;
import com.asindu.jinadasa_pos.enums.OrderType;
import com.asindu.jinadasa_pos.enums.PaymentMethod;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** A paid order. Only cancelling changes it after it is saved. */
@Entity
@Table(name = "orders")
@Getter
@Setter
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long billNumber;
    /** Made by the browser for each checkout, so the same checkout is never saved twice. */
    private String requestKey;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderType orderType;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private OrderStatus status = OrderStatus.COMPLETED;
    @ManyToOne(fetch = FetchType.LAZY)
    private Customer customer;
    private BigDecimal subtotal;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private DiscountType discountType;
    private BigDecimal discountValue = BigDecimal.ZERO;
    private BigDecimal discountAmount = BigDecimal.ZERO;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "discount_approved_by")
    private User discountApprovedBy;
    private BigDecimal total;
    private BigDecimal cost;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private PaymentMethod paymentMethod;
    private BigDecimal cashReceived;
    private BigDecimal changeAmount;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private LocalDateTime completedAt;
    private LocalDateTime cancelledAt;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cancelled_by")
    private User cancelledBy;
    private String cancelReason;
    @OneToMany(mappedBy = "order", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderLine> lines = new ArrayList<>();
}
