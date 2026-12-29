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
    /** Largest cashier discount, as a percentage of the subtotal. */
    private BigDecimal cashierDiscountLimit;
}
