package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.LoginRequest;
import com.asindu.jinadasa_pos.dto.response.LoginResponse;
import com.asindu.jinadasa_pos.dto.response.UserResponse;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.enums.Role;
import com.asindu.jinadasa_pos.exception.InvalidCredentialsException;
import com.asindu.jinadasa_pos.exception.OwnerApprovalFailedException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.UserMapper;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.security.AuthUser;
import com.asindu.jinadasa_pos.security.JwtService;
import com.asindu.jinadasa_pos.security.LoginAttempts;
import com.asindu.jinadasa_pos.service.AuthService;
import com.asindu.jinadasa_pos.util.TextUtil;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Optional;

@Service
public class AuthServiceImpl implements AuthService {
    private static final String BLOCKED = "Too many wrong passwords. Try again in 5 minutes.";

    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final JwtService jwt;
    private final LoginAttempts attempts;
    private final UserMapper mapper;
    private final String unknownUserHash;

    public AuthServiceImpl(UserRepository users, PasswordEncoder passwords, JwtService jwt, LoginAttempts attempts,
                           UserMapper mapper) {
        this.users = users;
        this.passwords = passwords;
        this.jwt = jwt;
        this.attempts = attempts;
        this.mapper = mapper;
        this.unknownUserHash = passwords.encode("unknown-user");
    }

    @Override
    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String username = TextUtil.username(request.username());
        if (attempts.isBlocked(username)) {
            throw new InvalidCredentialsException(BLOCKED);
        }
        User user = check(username, request.password())
                .orElseThrow(() -> new InvalidCredentialsException("The username or password is wrong."));
        return new LoginResponse(jwt.createToken(user), mapper.toResponse(user));
    }

    @Override
    @Transactional
    public void logout(AuthUser user) {
        find(user).endLogins();
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponse me(AuthUser user) {
        return mapper.toResponse(find(user));
    }

    @Override
    @Transactional(readOnly = true)
    public User approveAsOwner(String username, String password) {
        String name = TextUtil.username(username);
        if (attempts.isBlocked(name)) {
            throw new OwnerApprovalFailedException(BLOCKED);
        }
        return check(name, password)
                .filter(u -> u.getRole() == Role.OWNER)
                .orElseThrow(() -> new OwnerApprovalFailedException("The owner's username or password is wrong."));
    }

    private Optional<User> check(String username, String password) {
        Optional<User> user = users.findByUsername(username).filter(User::isActive);
        // Always compares a hash, so response time does not reveal which usernames exist.
        boolean matches = passwords.matches(password, user.map(User::getPasswordHash).orElse(unknownUserHash));
        if (user.isEmpty() || !matches) {
            attempts.failed(username);
            return Optional.empty();
        }
        attempts.succeeded(username);
        return user;
    }

    private User find(AuthUser user) {
        return users.findById(user.id()).orElseThrow(() -> new ResourceNotFoundException("User"));
    }
}
