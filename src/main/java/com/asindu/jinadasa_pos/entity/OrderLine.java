package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/** Names, prices and costs are copies made when the order was completed. */
@Entity
@Table(name = "order_lines")
@Getter
@Setter
public class OrderLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Order order;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ItemVariant variant;
    private String itemName;
    private String variantName;
    /** Includes the full portion price. */
    private BigDecimal unitPrice;
    private boolean fullPortion;
    private int quantity;
    /** Dish and extras, before discount. */
    private BigDecimal lineAmount;
    /** After this line's share of the order discount. */
    private BigDecimal lineNet;
    private BigDecimal lineCost;
    private boolean hadRecipe;
    @OneToMany(mappedBy = "orderLine", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderLineExtra> extras = new ArrayList<>();
    @OneToMany(mappedBy = "orderLine", cascade = CascadeType.PERSIST)
    @OrderBy("id")
    private List<OrderLineIngredient> ingredients = new ArrayList<>();
}
