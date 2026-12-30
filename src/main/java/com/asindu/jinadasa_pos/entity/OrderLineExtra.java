package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "order_line_extras")
@Getter
@Setter
public class OrderLineExtra {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private OrderLine orderLine;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Extra extra;
    private String extraName;
    private BigDecimal unitPrice;
    private int quantityPerPortion;
    private boolean hadRecipe;
}
