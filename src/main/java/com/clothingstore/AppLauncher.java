package com.clothingstore;

import com.clothingstore.config.DatabaseConfig;
import com.clothingstore.service.AuthService;
import com.clothingstore.service.BrandService;
import com.clothingstore.service.ItemService;
import com.clothingstore.service.SaleService;

public class AppLauncher {

    private final DatabaseConfig databaseConfig;
    private final AuthService authService;
    private final BrandService brandService;
    private final ItemService itemService;
    private final SaleService saleService;

    public AppLauncher() {
        this.databaseConfig = new DatabaseConfig();
        this.authService = new AuthService(databaseConfig);
        this.brandService = new BrandService(databaseConfig);
        this.itemService = new ItemService(databaseConfig);
        this.saleService = new SaleService(databaseConfig);
    }

    public AuthService getAuthService() {
        return authService;
    }

    public BrandService getBrandService() {
        return brandService;
    }

    public ItemService getItemService() {
        return itemService;
    }

    public SaleService getSaleService() {
        return saleService;
    }

    public static void main(String[] args) {
        AppLauncher app = new AppLauncher();
        System.out.println("Application initialized successfully!");
        System.out.println("Brands: " + app.getBrandService().getAllBrands().size());
        System.out.println("Items: " + app.getItemService().getAllItems().size());
    }
}