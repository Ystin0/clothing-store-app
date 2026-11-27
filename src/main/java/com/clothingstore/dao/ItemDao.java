package com.clothingstore.dao;

import com.clothingstore.dto.ItemDto;
import com.clothingstore.model.enums.Category;
import com.clothingstore.model.enums.ItemStatus;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface ItemDao {
    ItemDto create(ItemDto item);
    Optional<ItemDto> findById(Long id);
    List<ItemDto> findAll();
    List<ItemDto> findByFilters(String brandName, Category category,
                                String size, String color,
                                BigDecimal minPrice, BigDecimal maxPrice,
                                ItemStatus status);
    ItemDto update(ItemDto item);
    void delete(Long id);
    void updateQuantity(Long id, int newQuantity);
}