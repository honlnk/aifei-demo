package com.example.mybatisplusinventory.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("stock_records")
public class StockRecord {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private Integer productId;
    private String type;
    private Integer quantity;
    private Integer stockAfter;
    private String remark;
    private LocalDateTime createdAt;

    public StockRecord() {
    }

    public StockRecord(Integer id, Integer productId, String type, Integer quantity, Integer stockAfter, String remark, LocalDateTime createdAt) {
        this.id = id;
        this.productId = productId;
        this.type = type;
        this.quantity = quantity;
        this.stockAfter = stockAfter;
        this.remark = remark;
        this.createdAt = createdAt;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getProductId() {
        return productId;
    }

    public void setProductId(Integer productId) {
        this.productId = productId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getStockAfter() {
        return stockAfter;
    }

    public void setStockAfter(Integer stockAfter) {
        this.stockAfter = stockAfter;
    }

    public String getRemark() {
        return remark;
    }

    public void setRemark(String remark) {
        this.remark = remark;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
