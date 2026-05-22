package com.example.mybatisplusinventory.model;

public record StockChangeForm(
        int productId,
        int quantity,
        String remark
) {
}
