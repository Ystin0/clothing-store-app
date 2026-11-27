package com.clothingstore.dao.impl;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.BrandDao;
import com.clothingstore.dto.BrandDto;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class BrandDaoImpl implements BrandDao {

    private final DatabaseConfig databaseConfig;

    public BrandDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public BrandDto create(BrandDto brand) {
        String sql = "INSERT INTO brands (name) VALUES (?)";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, brand.name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    return new BrandDto(id, brand.name(), LocalDateTime.now());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create brand", e);
        }
        return null;
    }

    @Override
    public Optional<BrandDto> findById(Long id) {
        String sql = "SELECT id, name, created_at FROM brands WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find brand by id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<BrandDto> findAll() {
        String sql = "SELECT id, name, created_at FROM brands ORDER BY name";
        List<BrandDto> brands = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                brands.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all brands", e);
        }
        return brands;
    }

    @Override
    public BrandDto update(BrandDto brand) {
        String sql = "UPDATE brands SET name = ? WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, brand.name());
            ps.setLong(2, brand.id());
            ps.executeUpdate();
            return brand;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update brand", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM brands WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete brand", e);
        }
    }

    private BrandDto mapRow(ResultSet rs) throws SQLException {
        return new BrandDto(
                rs.getLong("id"),
                rs.getString("name"),
                rs.getTimestamp("created_at").toLocalDateTime()
        );
    }
}