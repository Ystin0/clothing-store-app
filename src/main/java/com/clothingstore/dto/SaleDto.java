package com.clothingstore.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record SaleDto(
        Long id,
        LocalDateTime saleDate,
        BigDecimal totalAmount,
        Long cashierId,
        String cashierLogin
) {}