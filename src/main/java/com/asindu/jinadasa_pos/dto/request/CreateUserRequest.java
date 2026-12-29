package com.asindu.jinadasa_pos.dto.request;

import com.asindu.jinadasa_pos.enums.Role;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Enter a username") @Size(max = 50, message = "Use 50 characters or fewer") String username,
        @NotBlank(message = "Enter a password") @Size(min = 8, max = 64, message = "Use 8 to 64 characters") String password,
        @NotNull(message = "Choose a role") Role role) {
    @Override
    public String toString() {
        return "CreateUserRequest[username=" + username + ", password=hidden, role=" + role + "]";
    }
}
