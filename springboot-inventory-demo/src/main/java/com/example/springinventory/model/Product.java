package com.example.springinventory.model;

import java.math.BigDecimal;

public record Product(
        int id,
        String sku,
        String name,
        String unit,
        BigDecimal costPrice,
        BigDecimal salePrice,
        int stock
) {
}
