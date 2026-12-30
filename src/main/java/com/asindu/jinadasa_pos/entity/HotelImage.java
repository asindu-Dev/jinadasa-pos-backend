package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/** Separate from Settings, so reading the settings does not load the photo. */
@Entity
@Table(name = "hotel_images")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class HotelImage {
    @Id
    private Long settingsId;
    private String contentType;
    @Column(columnDefinition = "mediumblob")
    private byte[] data;
}
