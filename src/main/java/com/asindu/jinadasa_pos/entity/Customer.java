package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "customers")
@Getter
@Setter
public class Customer {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    /** Digits only, see PhoneUtil. */
    private String phone;
    private String note;
    private boolean active = true;
}
