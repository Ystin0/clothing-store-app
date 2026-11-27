package com.clothingstore.util;

import com.clothingstore.config.DatabaseConfig;

import java.sql.Connection;
import java.sql.PreparedStatement;

/**
 * Утилита для создания пользователей с хешированными паролями.
 * Запускается ОДИН РАЗ перед первым запуском приложения.
 *
 * По ТЗ (6 баллов): пароли должны храниться в виде хеша с солью (SHA-256 + SecureRandom)
 */
public class PasswordGenerator {

    public static void main(String[] args) {
        DatabaseConfig dbConfig = new DatabaseConfig();

        System.out.println("=== Создание пользователей с хешированными паролями ===\n");

        // Создаём admin с паролем "admin123"
        createUser(dbConfig, "admin", "admin123", "ADMIN");

        // Создаём cashier1 с паролем "cash123"
        createUser(dbConfig, "cashier1", "cash123", "CASHIER");

        System.out.println("\n✅ Users created with hashed passwords!");
        System.out.println("Тестовые данные для входа:");
        System.out.println("  Admin:    login=admin,     password=admin123");
        System.out.println("  Cashier:  login=cashier1,  password=cash123");
    }

    private static void createUser(DatabaseConfig dbConfig, String login, String password, String role) {
        // Генерируем соль и хеш
        String salt = PasswordHasher.generateSalt();
        String hash = PasswordHasher.hashPassword(password, salt);

        String sql = "INSERT INTO users (login, password_hash, salt, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, login);
            ps.setString(2, hash);
            ps.setString(3, salt);
            ps.setString(4, role);
            ps.executeUpdate();

            System.out.println("✅ Created user: " + login + " (role: " + role + ")");
        } catch (Exception e) {
            System.out.println("⚠️  User '" + login + "' already exists or error: " + e.getMessage());
        }
    }
}