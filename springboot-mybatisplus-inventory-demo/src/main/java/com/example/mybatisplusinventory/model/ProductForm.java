package com.example.mybatisplusinventory.model;

import java.math.BigDecimal;

public record ProductForm(
        String sku,
        String name,
        String unit,
        BigDecimal costPrice,
        BigDecimal salePrice
) {
}
