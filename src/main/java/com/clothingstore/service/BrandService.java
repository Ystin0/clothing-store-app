package com.clothingstore.service;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.dao.BrandDao;
import com.clothingstore.dao.impl.BrandDaoImpl;
import com.clothingstore.dto.BrandDto;
import com.clothingstore.exception.ValidationException;

import java.util.List;

public class BrandService {

    private final BrandDao brandDao;

    public BrandService(DatabaseConfig databaseConfig) {
        this.brandDao = new BrandDaoImpl(databaseConfig);
    }

    public BrandDto createBrand(String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Brand name cannot be empty");
        }
        if (name.length() > 100) {
            throw new ValidationException("Brand name too long (max 100 characters)");
        }
        BrandDto brand = new BrandDto(null, name.trim(), null);
        return brandDao.create(brand);
    }

    public List<BrandDto> getAllBrands() {
        return brandDao.findAll();
    }

    public BrandDto updateBrand(Long id, String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Brand name cannot be empty");
        }
        BrandDto brand = new BrandDto(id, name.trim(), null);
        return brandDao.update(brand);
    }

    public void deleteBrand(Long id) {
        brandDao.delete(id);
    }
}