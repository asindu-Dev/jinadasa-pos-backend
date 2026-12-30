package com.asindu.jinadasa_pos.security;

import com.asindu.jinadasa_pos.config.AppProperties;
import com.asindu.jinadasa_pos.entity.User;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@Service
public class JwtService {
    static final String VERSION_CLAIM = "ver";

    private final JwtEncoder encoder;
    private final Clock clock;
    private final Duration expiry;

    public JwtService(AppProperties properties, Clock clock) {
        this.encoder = new NimbusJwtEncoder(new ImmutableSecret<>(key(properties)));
        this.clock = clock;
        this.expiry = Duration.ofHours(properties.jwt().expiryHours());
    }

    public String createToken(User user) {
        Instant now = clock.instant();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject(user.getId().toString())
                .claim(VERSION_CLAIM, user.getTokenVersion())
                .issuedAt(now)
                .expiresAt(now.plus(expiry))
                .build();
        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        return encoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
    }

    private static SecretKey key(AppProperties properties) {
        return new SecretKeySpec(properties.jwt().secret().getBytes(StandardCharsets.UTF_8), "HmacSHA256");
    }

    @Configuration
    static class DecoderConfig {
        @Bean
        JwtDecoder jwtDecoder(AppProperties properties) {
            return NimbusJwtDecoder.withSecretKey(key(properties)).macAlgorithm(MacAlgorithm.HS256).build();
        }
    }
}
