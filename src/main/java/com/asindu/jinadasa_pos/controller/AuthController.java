package com.asindu.jinadasa_pos.controller;

import com.asindu.jinadasa_pos.dto.request.LoginRequest;
import com.asindu.jinadasa_pos.dto.response.LoginResponse;
import com.asindu.jinadasa_pos.dto.response.UserResponse;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.CurrentUser;
import com.asindu.jinadasa_pos.service.AuthService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
    private final AuthService service;

    @PostMapping("/login")
    LoginResponse login(@Valid @RequestBody LoginRequest request) {
        return service.login(request);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(@CurrentUser AuthUser user) {
        service.logout(user);
    }

    @GetMapping("/me")
    UserResponse me(@CurrentUser AuthUser user) {
        return service.me(user);
    }
}
