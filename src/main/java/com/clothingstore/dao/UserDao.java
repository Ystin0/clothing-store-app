package com.clothingstore.dao;

import com.clothingstore.dto.UserDto;

import java.util.Optional;

public interface UserDao {
    UserDto create(String login, String passwordHash, String salt, String role);
    Optional<UserDto> findByLogin(String login);
    Optional<UserDto> findById(Long id);
}