package com.example.Club_Cycle.mapper;

import com.example.Club_Cycle.dto.CreateUserRequest;
import com.example.Club_Cycle.dto.UpdateUserRequest;
import com.example.Club_Cycle.dto.UserResponse;
import com.example.Club_Cycle.model.UserModel;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserModel toNewUser(CreateUserRequest request) {
        return UserModel.builder()
                .name(request.name())
                .username(request.username())
                .email(request.email())
                .password(request.password())
                .designation(request.designation())
                .description(request.description())
                .role(request.role())
                .build();
    }

    public UserModel toUpdatedUser(UpdateUserRequest request) {
        return UserModel.builder()
                .name(request.name())
                .username(request.username())
                .email(request.email())
                .password(request.password())
                .designation(request.designation())
                .description(request.description())
                .role(request.role())
                .build();
    }

    public UserResponse toResponse(UserModel user) {
        return new UserResponse(
                user.getId(),
                user.getName(),
                user.getUsername(),
                user.getEmail(),
                user.getDesignation(),
                user.getDescription(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
