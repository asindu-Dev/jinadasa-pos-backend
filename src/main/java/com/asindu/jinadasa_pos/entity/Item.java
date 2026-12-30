package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Entity
@Table(name = "items")
@Getter
@Setter
public class Item {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Category category;
    private String name;
    private boolean active = true;
    /** Whether customers can order a full portion. */
    private boolean fullPortion;
    /** Whether the menu shows the item once and the cashier chooses the variant on the order line. */
    private boolean chooseInOrder;
    /** Changes with every new photo. Empty when there is none. */
    private String imageVersion;
    @OneToMany(mappedBy = "item", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @OrderBy("id")
    private List<ItemVariant> variants = new ArrayList<>();
    /** The extras that can be added to this item. */
    @ManyToMany
    @JoinTable(name = "item_extras", joinColumns = @JoinColumn(name = "item_id"),
            inverseJoinColumns = @JoinColumn(name = "extra_id"))
    private Set<Extra> extras = new LinkedHashSet<>();
}
