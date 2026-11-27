package com.clothingstore.dao;

import com.clothingstore.dto.SaleDto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface SaleDao {
    SaleDto create(BigDecimal totalAmount, Long cashierId);
    List<SaleDto> findByDate(LocalDate date);
    List<SaleDto> findAll();
}