package com.clothingstore.dao.impl;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.UserDao;
import com.clothingstore.dto.UserDto;
import com.clothingstore.model.enums.UserRole;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.Optional;

public class UserDaoImpl implements UserDao {

    private final DatabaseConfig databaseConfig;

    public UserDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public UserDto create(String login, String passwordHash, String salt, String role) {
        String sql = "INSERT INTO users (login, password_hash, salt, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, login);
            ps.setString(2, passwordHash);
            ps.setString(3, salt);
            ps.setString(4, role);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    return new UserDto(id, login, UserRole.valueOf(role), LocalDateTime.now());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create user", e);
        }
        return null;
    }

    @Override
    public Optional<UserDto> findByLogin(String login) {
        String sql = "SELECT id, login, role, created_at FROM users WHERE login = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by login", e);
        }
        return Optional.empty();
    }

    @Override
    public Optional<UserDto> findById(Long id) {
        String sql = "SELECT id, login, role, created_at FROM users WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user by id", e);
        }
        return Optional.empty();
    }

    public Optional<UserCredentials> findCredentialsByLogin(String login) {
        String sql = "SELECT id, login, password_hash, salt, role, created_at FROM users WHERE login = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, login);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    UserDto user = mapRow(rs);
                    String hash = rs.getString("password_hash");
                    String salt = rs.getString("salt");
                    return Optional.of(new UserCredentials(user, hash, salt));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find user credentials", e);
        }
        return Optional.empty();
    }

    private UserDto mapRow(ResultSet rs) throws SQLException {
        return new UserDto(
                rs.getLong("id"),
                rs.getString("login"),
                UserRole.valueOf(rs.getString("role")),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }

    public record UserCredentials(UserDto user, String passwordHash, String salt) {}
}