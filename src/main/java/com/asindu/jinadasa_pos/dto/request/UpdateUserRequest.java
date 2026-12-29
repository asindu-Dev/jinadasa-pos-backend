package com.asindu.jinadasa_pos.dto.request;

import com.asindu.jinadasa_pos.enums.Role;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

/** A missing password keeps the current one. */
public record UpdateUserRequest(
        @NotNull(message = "Choose a role") Role role,
        @NotNull(message = "Choose a status") Boolean active,
        @Size(min = 8, max = 64, message = "Use 8 to 64 characters") String password) {
    @Override
    public String toString() {
        return "UpdateUserRequest[role=" + role + ", active=" + active + ", password=hidden]";
    }
}
