package com.clothingstore.dto;

import com.clothingstore.model.enums.UserRole;

import java.time.LocalDateTime;

public record UserDto(
        Long id,
        String login,
        UserRole role,
        LocalDateTime createdAt
) {}