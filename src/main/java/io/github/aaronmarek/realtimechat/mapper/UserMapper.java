package io.github.aaronmarek.realtimechat.mapper;

import io.github.aaronmarek.realtimechat.dto.UserResponse;
import io.github.aaronmarek.realtimechat.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getDisplayName(),
                user.getCreatedAt());
    }
}
