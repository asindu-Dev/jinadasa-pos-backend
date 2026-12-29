package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

/** One ingredient of a variant or an extra. Exactly one of variantId and extraId is set. */
@Entity
@Table(name = "recipe_lines")
@Getter
@Setter
public class RecipeLine {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long variantId;
    private Long extraId;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Ingredient ingredient;
    private BigDecimal quantity;
}
