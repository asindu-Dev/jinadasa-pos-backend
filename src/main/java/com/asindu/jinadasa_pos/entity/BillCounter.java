package com.asindu.jinadasa_pos.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;

@Entity
@Table(name = "bill_counter")
@Getter
public class BillCounter {
    public static final long ONLY_ID = 1L;

    @Id
    private Long id;
    private long lastNumber;

    public long next() {
        return ++lastNumber;
    }
}
