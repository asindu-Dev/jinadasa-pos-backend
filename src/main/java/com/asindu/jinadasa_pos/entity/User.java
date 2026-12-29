package com.asindu.jinadasa_pos.entity;

import com.asindu.jinadasa_pos.enums.Role;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "users")
@Getter
@Setter
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String username;
    private String passwordHash;
    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    private Role role;
    private boolean active = true;
    /** Increased to end every login this user currently has. */
    private int tokenVersion;

    public void endLogins() {
        tokenVersion++;
    }
}
