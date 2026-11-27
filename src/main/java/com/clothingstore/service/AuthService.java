package com.clothingstore.service;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.impl.UserDaoImpl;
import com.clothingstore.dto.UserDto;
import com.clothingstore.exception.AccessDeniedException;
import com.clothingstore.exception.ValidationException;
import com.clothingstore.model.enums.UserRole;
import com.clothingstore.util.PasswordHasher;

public class AuthService {

    private final UserDaoImpl userDao;
    private UserDto currentUser;

    public AuthService(DatabaseConfig databaseConfig) {
        this.userDao = new UserDaoImpl(databaseConfig);
    }

    public UserDto login(String login, String password) {
        if (login == null || login.isBlank()) {
            throw new ValidationException("Login cannot be empty");
        }
        if (password == null || password.isBlank()) {
            throw new ValidationException("Password cannot be empty");
        }

        UserDaoImpl.UserCredentials credentials = userDao.findCredentialsByLogin(login)
                .orElseThrow(() -> new ValidationException("User not found"));

        boolean isValid = PasswordHasher.verifyPassword(
                password,
                credentials.salt(),
                credentials.passwordHash()
        );

        if (!isValid) {
            throw new ValidationException("Invalid password");
        }

        this.currentUser = credentials.user();
        return currentUser;
    }

    public void logout() {
        this.currentUser = null;
    }

    public UserDto getCurrentUser() {
        return currentUser;
    }

    public boolean isAdmin() {
        return currentUser != null && currentUser.role() == UserRole.ADMIN;
    }

    public boolean isCashier() {
        return currentUser != null && currentUser.role() == UserRole.CASHIER;
    }

    public void requireAdmin() {
        if (!isAdmin()) {
            throw new AccessDeniedException("Admin access required");
        }
    }
}