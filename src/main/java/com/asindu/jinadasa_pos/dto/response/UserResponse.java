package com.asindu.jinadasa_pos.dto.response;

import com.asindu.jinadasa_pos.enums.Role;

public record UserResponse(Long id, String username, Role role, boolean active) {
}
