package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Separate from Item, so listing the menu does not load the photos. */
@Entity
@Table(name = "item_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class ItemImage {
    @Id
    private Long itemId;
    private String contentType;
    @Column(columnDefinition = "mediumblob")
    private byte[] data;
}
