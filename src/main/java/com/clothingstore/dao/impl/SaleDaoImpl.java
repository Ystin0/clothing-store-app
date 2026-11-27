package com.clothingstore.dao.impl;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.SaleDao;
import com.clothingstore.dto.SaleDto;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class SaleDaoImpl implements SaleDao {

    private final DatabaseConfig databaseConfig;

    public SaleDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public SaleDto create(BigDecimal totalAmount, Long cashierId) {
        String sql = "INSERT INTO sales (total_amount, cashier_id) VALUES (?, ?)";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setBigDecimal(1, totalAmount);
            ps.setLong(2, cashierId);
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    return new SaleDto(id, LocalDateTime.now(), totalAmount, cashierId, null);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create sale", e);
        }
        return null;
    }

    @Override
    public List<SaleDto> findByDate(LocalDate date) {
        String sql = "SELECT s.id, s.sale_date, s.total_amount, s.cashier_id, u.login as cashier_login " +
                "FROM sales s LEFT JOIN users u ON s.cashier_id = u.id " +
                "WHERE DATE(s.sale_date) = ? ORDER BY s.sale_date DESC";
        List<SaleDto> sales = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(date));
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    sales.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find sales by date", e);
        }
        return sales;
    }

    @Override
    public List<SaleDto> findAll() {
        String sql = "SELECT s.id, s.sale_date, s.total_amount, s.cashier_id, u.login as cashier_login " +
                "FROM sales s LEFT JOIN users u ON s.cashier_id = u.id " +
                "ORDER BY s.sale_date DESC";
        List<SaleDto> sales = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                sales.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all sales", e);
        }
        return sales;
    }

    private SaleDto mapRow(ResultSet rs) throws SQLException {
        return new SaleDto(
                rs.getLong("id"),
                rs.getTimestamp("sale_date").toLocalDateTime(),
                rs.getBigDecimal("total_amount"),
                rs.getLong("cashier_id"),
                rs.getString("cashier_login")
        );
    }
}