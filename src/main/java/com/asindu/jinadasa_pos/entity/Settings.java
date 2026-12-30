package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "settings")
@Getter
@Setter
public class Settings {
    public static final long ONLY_ID = 1L;

    @Id
    private Long id;
    private String hotelName;
    private String address;
    private String phone;
    private String footerMessage;
    private String openingHours;
    /** The year the hotel started. Optional. */
    private Integer foundedYear;
    /** Changes with every new hotel photo. Empty when there is none. */
    private String imageVersion;
    /** Largest cashier discount, as a percentage of the subtotal. */
    private BigDecimal cashierDiscountLimit;
    /** Added to the dish price for a full portion. */
    private BigDecimal fullPortionPrice;
    /** How much of the normal recipe a full portion uses. */
    private BigDecimal fullPortionRecipePercent;
}
