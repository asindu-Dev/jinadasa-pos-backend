package com.asindu.jinadasa_pos.config;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.util.List;

@Validated
@ConfigurationProperties("app")
public record AppProperties(@Valid @NotNull Jwt jwt, Cors cors, Owner owner) {
    public record Jwt(@NotNull @Size(min = 32, message = "JWT_SECRET must have at least 32 characters") String secret,
                      @Min(1) int expiryHours) {
    }

    public record Cors(List<String> allowedOrigins) {
    }

    public record Owner(String username, String password) {
    }
}
