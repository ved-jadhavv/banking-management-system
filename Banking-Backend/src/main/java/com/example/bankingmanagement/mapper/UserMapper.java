package com.example.bankingmanagement.mapper;

import com.example.bankingmanagement.dto.response.UserResponse;
import com.example.bankingmanagement.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getFullName(), user.getEmail(),
                user.getRole().name(), user.isEnabled(), user.getCreatedAt());
    }
}
