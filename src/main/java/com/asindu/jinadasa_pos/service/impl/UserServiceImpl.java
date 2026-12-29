package com.asindu.jinadasa_pos.service.impl;

import com.asindu.jinadasa_pos.dto.request.CreateUserRequest;
import com.asindu.jinadasa_pos.dto.request.UpdateUserRequest;
import com.asindu.jinadasa_pos.dto.response.UserResponse;
import com.asindu.jinadasa_pos.entity.User;
import com.asindu.jinadasa_pos.enums.Role;
import com.asindu.jinadasa_pos.exception.BusinessRuleException;
import com.asindu.jinadasa_pos.exception.DuplicateResourceException;
import com.asindu.jinadasa_pos.exception.ResourceNotFoundException;
import com.asindu.jinadasa_pos.mapper.UserMapper;
import com.asindu.jinadasa_pos.repository.UserRepository;
import com.asindu.jinadasa_pos.service.UserService;
import com.asindu.jinadasa_pos.util.TextUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final UserMapper mapper;

    @Override
    @Transactional(readOnly = true)
    public List<UserResponse> list() {
        return users.findAllByOrderByUsername().stream().map(mapper::toResponse).toList();
    }

    @Override
    @Transactional
    public UserResponse create(CreateUserRequest request) {
        String username = TextUtil.username(request.username());
        if (users.existsByUsername(username)) {
            throw new DuplicateResourceException("This username is already used.");
        }
        User user = new User();
        user.setUsername(username);
        user.setPasswordHash(hash(request.password()));
        user.setRole(request.role());
        return mapper.toResponse(users.save(user));
    }

    @Override
    @Transactional
    public UserResponse update(Long id, UpdateUserRequest request) {
        List<User> owners = users.lockActiveOwners();
        User user = users.findById(id).orElseThrow(() -> new ResourceNotFoundException("User"));
        boolean staysActiveOwner = request.active() && request.role() == Role.OWNER;
        if (!staysActiveOwner && owners.size() == 1 && owners.get(0).getId().equals(id)) {
            throw new BusinessRuleException("The last active owner cannot be deactivated or made a cashier.");
        }
        boolean passwordChanged = request.password() != null;
        if (passwordChanged) {
            user.setPasswordHash(hash(request.password()));
        }
        if (passwordChanged || (user.isActive() && !request.active())) {
            user.endLogins();
        }
        user.setRole(request.role());
        user.setActive(request.active());
        return mapper.toResponse(user);
    }

    private String hash(String password) {
        // BCrypt accepts at most 72 bytes, and some characters use several bytes.
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {
            throw new BusinessRuleException("This password is too long.");
        }
        return passwords.encode(password);
    }
}
