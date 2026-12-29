package com.asindu.jinadasa_pos.security;

import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.stereotype.Component;

import java.util.List;

/** Checks the user in the database on every request, so role changes and logouts apply immediately. */
@Component
@RequiredArgsConstructor
public class ActiveUserJwtConverter implements Converter<Jwt, AbstractAuthenticationToken> {
    private final UserRepository users;

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        Number version = jwt.getClaim(JwtService.VERSION_CLAIM);
        User user = users.findById(Long.valueOf(jwt.getSubject()))
                .filter(User::isActive)
                .filter(u -> version != null && u.getTokenVersion() == version.intValue())
                .orElseThrow(() -> new InvalidBearerTokenException("This login has ended"));
        return new UsernamePasswordAuthenticationToken(
                new AuthUser(user.getId(), user.getUsername(), user.getRole()), null,
                List.of(new SimpleGrantedAuthority("ROLE_" + user.getRole())));
    }
}
