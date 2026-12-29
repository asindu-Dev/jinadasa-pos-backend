package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** What a line used, including its extras. Cancelling returns exactly these quantities. */
@Entity
@Table(name = "order_line_ingredients")
@Getter
@Setter
public class OrderLineIngredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private OrderLine orderLine;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Ingredient ingredient;
    private BigDecimal quantity;
    private BigDecimal unitCost;
}
