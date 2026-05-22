package com.example.springinventory.model;

public record StockChangeForm(
        int productId,
        int quantity,
        String remark
) {
}
