package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "item_variants")
@Getter
@Setter
public class ItemVariant {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Item item;
    private String name;
    private BigDecimal price;
    private boolean active = true;
    /** Changes with every new photo. Empty when there is none. */
    private String imageVersion;
}
