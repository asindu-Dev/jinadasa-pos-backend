package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "cost_corrections")
@Getter
@Setter
public class CostCorrection {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Ingredient ingredient;
    private BigDecimal oldCost;
    private BigDecimal newCost;
    private String reason;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private LocalDateTime createdAt;
}
