package com.asindu.jinadasa_pos.security;

import com.asindu.jinadasa_pos.enums.Role;

/** The signed-in user, available in controllers through {@link CurrentUser}. */
public record AuthUser(Long id, String username, Role role) {
    public boolean isOwner() {
        return role == Role.OWNER;
    }
}
