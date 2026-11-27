package com.clothingstore.dao.impl;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.ItemDao;
import com.clothingstore.dto.ItemDto;
import com.clothingstore.model.enums.Category;
import com.clothingstore.model.enums.ItemStatus;

import java.math.BigDecimal;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class ItemDaoImpl implements ItemDao {

    private final DatabaseConfig databaseConfig;

    public ItemDaoImpl(DatabaseConfig databaseConfig) {
        this.databaseConfig = databaseConfig;
    }

    @Override
    public ItemDto create(ItemDto item) {
        String sql = "INSERT INTO items (brand_id, name, category, size, color, price, quantity, status) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, item.brandId());
            ps.setString(2, item.name());
            ps.setString(3, item.category().name());
            ps.setString(4, item.size());
            ps.setString(5, item.color());
            ps.setBigDecimal(6, item.price());
            ps.setInt(7, item.quantity());
            ps.setString(8, item.status().name());
            ps.executeUpdate();
            try (ResultSet rs = ps.getGeneratedKeys()) {
                if (rs.next()) {
                    Long id = rs.getLong(1);
                    return new ItemDto(id, item.brandId(), null, item.name(), item.category(),
                            item.size(), item.color(), item.price(), item.quantity(),
                            item.status(), LocalDateTime.now(), LocalDateTime.now());
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to create item", e);
        }
        return null;
    }

    @Override
    public Optional<ItemDto> findById(Long id) {
        String sql = "SELECT i.id, i.brand_id, b.name as brand_name, i.name, i.category, " +
                "i.size, i.color, i.price, i.quantity, i.status, i.created_at, i.updated_at " +
                "FROM items i LEFT JOIN brands b ON i.brand_id = b.id WHERE i.id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find item by id", e);
        }
        return Optional.empty();
    }

    @Override
    public List<ItemDto> findAll() {
        String sql = "SELECT i.id, i.brand_id, b.name as brand_name, i.name, i.category, " +
                "i.size, i.color, i.price, i.quantity, i.status, i.created_at, i.updated_at " +
                "FROM items i LEFT JOIN brands b ON i.brand_id = b.id ORDER BY i.name";
        List<ItemDto> items = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                items.add(mapRow(rs));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find all items", e);
        }
        return items;
    }

    @Override
    public List<ItemDto> findByFilters(String brandName, Category category,
                                       String size, String color,
                                       BigDecimal minPrice, BigDecimal maxPrice,
                                       ItemStatus status) {
        StringBuilder sql = new StringBuilder(
                "SELECT i.id, i.brand_id, b.name as brand_name, i.name, i.category, " +
                        "i.size, i.color, i.price, i.quantity, i.status, i.created_at, i.updated_at " +
                        "FROM items i LEFT JOIN brands b ON i.brand_id = b.id WHERE 1=1"
        );
        List<Object> params = new ArrayList<>();

        if (brandName != null && !brandName.isEmpty()) {
            sql.append(" AND b.name = ?");
            params.add(brandName);
        }
        if (category != null) {
            sql.append(" AND i.category = ?");
            params.add(category.name());
        }
        if (size != null && !size.isEmpty()) {
            sql.append(" AND i.size = ?");
            params.add(size);
        }
        if (color != null && !color.isEmpty()) {
            sql.append(" AND i.color = ?");
            params.add(color);
        }
        if (minPrice != null) {
            sql.append(" AND i.price >= ?");
            params.add(minPrice);
        }
        if (maxPrice != null) {
            sql.append(" AND i.price <= ?");
            params.add(maxPrice);
        }
        if (status != null) {
            sql.append(" AND i.status = ?");
            params.add(status.name());
        }
        sql.append(" ORDER BY i.name");

        List<ItemDto> items = new ArrayList<>();
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setObject(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    items.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Failed to find items by filters", e);
        }
        return items;
    }

    @Override
    public ItemDto update(ItemDto item) {
        String sql = "UPDATE items SET brand_id = ?, name = ?, category = ?, size = ?, " +
                "color = ?, price = ?, quantity = ?, status = ? WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, item.brandId());
            ps.setString(2, item.name());
            ps.setString(3, item.category().name());
            ps.setString(4, item.size());
            ps.setString(5, item.color());
            ps.setBigDecimal(6, item.price());
            ps.setInt(7, item.quantity());
            ps.setString(8, item.status().name());
            ps.setLong(9, item.id());
            ps.executeUpdate();
            return item;
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update item", e);
        }
    }

    @Override
    public void delete(Long id) {
        String sql = "DELETE FROM items WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to delete item", e);
        }
    }

    @Override
    public void updateQuantity(Long id, int newQuantity) {
        String sql = "UPDATE items SET quantity = ? WHERE id = ?";
        try (Connection conn = databaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, newQuantity);
            ps.setLong(2, id);
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Failed to update quantity", e);
        }
    }

    private ItemDto mapRow(ResultSet rs) throws SQLException {
        return new ItemDto(
                rs.getLong("id"),
                rs.getLong("brand_id"),
                rs.getString("brand_name"),
                rs.getString("name"),
                Category.valueOf(rs.getString("category")),
                rs.getString("size"),
                rs.getString("color"),
                rs.getBigDecimal("price"),
                rs.getInt("quantity"),
                ItemStatus.valueOf(rs.getString("status")),
                rs.getTimestamp("created_at").toLocalDateTime(),
                rs.getTimestamp("updated_at").toLocalDateTime()
        );
    }
}