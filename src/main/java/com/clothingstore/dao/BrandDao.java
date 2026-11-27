package com.clothingstore.dao;

import com.clothingstore.dto.BrandDto;

import java.util.List;
import java.util.Optional;

public interface BrandDao {
    BrandDto create(BrandDto brand);
    Optional<BrandDto> findById(Long id);
    List<BrandDto> findAll();
    BrandDto update(BrandDto brand);
    void delete(Long id);
}