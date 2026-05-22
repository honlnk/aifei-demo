package com.example.springinventory.model;

import java.time.LocalDateTime;

public record StockRecord(
        int id,
        int productId,
        String type,
        int quantity,
        int stockAfter,
        String remark,
        LocalDateTime createdAt
) {
}
