package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.LoginRequest;
import com.asindu.jinadasa_pos.dto.response.LoginResponse;
import com.asindu.jinadasa_pos.dto.response.UserResponse;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.security.AuthUser;

public interface AuthService {
    LoginResponse login(LoginRequest request);

    void logout(AuthUser user);

    UserResponse me(AuthUser user);

    /** Checks owner credentials for a large discount and returns that owner. Used only by other services. */
    User approveAsOwner(String username, String password);
}
