package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Separate from ItemVariant, so listing the menu does not load the photos. */
@Entity
@Table(name = "variant_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class VariantImage {
    @Id
    private Long variantId;
    private String contentType;
    @Column(columnDefinition = "mediumblob")
    private byte[] data;
}
