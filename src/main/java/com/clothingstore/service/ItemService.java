package com.clothingstore.service;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.ItemDao;
import com.clothingstore.dao.impl.ItemDaoImpl;
import com.clothingstore.dto.ItemDto;
import com.clothingstore.exception.EntityNotFoundException;
import com.clothingstore.exception.ValidationException;
import com.clothingstore.model.enums.Category;
import com.clothingstore.model.enums.ItemStatus;

import java.math.BigDecimal;
import java.util.List;

public class ItemService {

    private final ItemDao itemDao;

    public ItemService(DatabaseConfig databaseConfig) {
        this.itemDao = new ItemDaoImpl(databaseConfig);
    }

    public ItemDto createItem(Long brandId, String name, Category category,
                              String size, String color, BigDecimal price,
                              Integer quantity) {
        validateItem(name, category, size, color, price, quantity);

        ItemDto item = new ItemDto(null, brandId, null, name, category,
                size, color, price, quantity,
                ItemStatus.IN_STOCK, null, null);
        return itemDao.create(item);
    }

    public List<ItemDto> getAllItems() {
        return itemDao.findAll();
    }

    public ItemDto getItemById(Long id) {
        return itemDao.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Item not found: " + id));
    }

    public List<ItemDto> getItemsByFilters(String brandName, Category category,
                                           String size, String color,
                                           BigDecimal minPrice, BigDecimal maxPrice,
                                           ItemStatus status) {
        return itemDao.findByFilters(brandName, category, size, color,
                minPrice, maxPrice, status);
    }

    public ItemDto updateItem(Long id, Long brandId, String name, Category category,
                              String size, String color, BigDecimal price,
                              Integer quantity, ItemStatus status) {
        validateItem(name, category, size, color, price, quantity);

        ItemDto item = new ItemDto(id, brandId, null, name, category,
                size, color, price, quantity, status, null, null);
        return itemDao.update(item);
    }

    public void deleteItem(Long id) {
        itemDao.delete(id);
    }

    private void validateItem(String name, Category category, String size,
                              String color, BigDecimal price, Integer quantity) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Item name cannot be empty");
        }
        if (category == null) {
            throw new ValidationException("Category is required");
        }
        if (size == null || size.isBlank()) {
            throw new ValidationException("Size is required");
        }
        if (color == null || color.isBlank()) {
            throw new ValidationException("Color is required");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Price must be positive");
        }
        if (quantity == null || quantity < 0) {
            throw new ValidationException("Quantity cannot be negative");
        }
    }
}