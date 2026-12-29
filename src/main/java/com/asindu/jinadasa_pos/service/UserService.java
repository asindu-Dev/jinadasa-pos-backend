package com.asindu.jinadasa_pos.service;

import com.asindu.jinadasa_pos.dto.request.CreateUserRequest;
import com.asindu.jinadasa_pos.dto.request.UpdateUserRequest;
import com.asindu.jinadasa_pos.dto.response.UserResponse;

import java.util.List;

public interface UserService {
    List<UserResponse> list();

    UserResponse create(CreateUserRequest request);

    UserResponse update(Long id, UpdateUserRequest request);
}
