package com.asindu.jinadasa_pos.mapper;

import com.asindu.jinadasa_pos.dto.response.UserResponse;
import com.asindu.jinadasa_pos.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getRole(), u.isActive());
    }
}
