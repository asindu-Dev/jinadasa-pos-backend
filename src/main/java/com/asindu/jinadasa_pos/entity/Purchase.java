package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "purchases")
@Getter
@Setter
public class Purchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Ingredient ingredient;
    private BigDecimal quantity;
    private BigDecimal totalPrice;
    private LocalDate purchaseDate;
    private String supplier;
    private String note;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private User user;
    private LocalDateTime createdAt;
}
