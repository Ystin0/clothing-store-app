package com.clothingstore.service;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.ItemDao;
import com.clothingstore.dao.SaleDao;
import com.clothingstore.dao.impl.ItemDaoImpl;
import com.clothingstore.dao.impl.SaleDaoImpl;
import com.clothingstore.dto.ItemDto;
import com.clothingstore.dto.SaleDto;
import com.clothingstore.exception.InsufficientStockException;
import com.clothingstore.exception.ValidationException;
import com.clothingstore.model.enums.ItemStatus;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public class SaleService {

    private final SaleDao saleDao;
    private final ItemDao itemDao;

    public SaleService(DatabaseConfig databaseConfig) {
        this.saleDao = new SaleDaoImpl(databaseConfig);
        this.itemDao = new ItemDaoImpl(databaseConfig);
    }

    public SaleDto createSale(Long itemId, int quantity, Long cashierId) {
        if (quantity <= 0) {
            throw new ValidationException("Quantity must be positive");
        }
        if (cashierId == null) {
            throw new ValidationException("Cashier ID is required");
        }

        ItemDto item = itemDao.findById(itemId)
                .orElseThrow(() -> new ValidationException("Item not found"));

        if (item.status() != ItemStatus.IN_STOCK) {
            throw new ValidationException("Item is not available for sale");
        }

        if (item.quantity() < quantity) {
            throw new InsufficientStockException(
                    "Not enough stock. Available: " + item.quantity() +
                            ", Requested: " + quantity
            );
        }

        BigDecimal totalAmount = item.price().multiply(BigDecimal.valueOf(quantity));

        SaleDto sale = saleDao.create(totalAmount, cashierId);

        int newQuantity = item.quantity() - quantity;
        itemDao.updateQuantity(itemId, newQuantity);

        if (newQuantity == 0) {
            ItemDto updatedItem = new ItemDto(
                    item.id(), item.brandId(), item.brandName(), item.name(),
                    item.category(), item.size(), item.color(), item.price(),
                    0, ItemStatus.SOLD_OUT, item.createdAt(), item.updatedAt()
            );
            itemDao.update(updatedItem);
        }

        return sale;
    }

    public List<SaleDto> getSalesByDate(LocalDate date) {
        return saleDao.findByDate(date);
    }

    public List<SaleDto> getAllSales() {
        return saleDao.findAll();
    }
}