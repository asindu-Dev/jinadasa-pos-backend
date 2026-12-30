package com.asindu.jinadasa_pos.entity;

import com.asindu.jinadasa_pos.enums.UnitType;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;

@Entity
@Table(name = "ingredients")
@Getter
@Setter
public class Ingredient {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String name;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private UnitType unitType;
    /** Changed only by StockService. Can be negative, because low stock never blocks a sale. */
    private BigDecimal quantity = BigDecimal.ZERO;
    /** Cost of one g, ml or piece. */
    private BigDecimal averageCost = BigDecimal.ZERO;
    private BigDecimal warningLevel = BigDecimal.ZERO;
    private boolean active = true;

    public boolean isLow() {
        return quantity.compareTo(warningLevel) <= 0;
    }
}
