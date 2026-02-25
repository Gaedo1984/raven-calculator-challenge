package com.raven.challenge.calculator.mapper;

import com.raven.challenge.calculator.dto.auth.RegisterRequest;
import com.raven.challenge.calculator.dto.auth.UserResponse;
import com.raven.challenge.calculator.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {
    public User toEntity(RegisterRequest request) {
        if (request == null) return null;

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());

        return user;
    }

    public UserResponse toResponse(User user) {
        if (user == null) return null;
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getCreatedAt()
        );
    }
}
