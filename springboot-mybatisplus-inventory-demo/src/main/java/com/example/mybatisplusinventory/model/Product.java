package com.example.mybatisplusinventory.model;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.math.BigDecimal;

@TableName("products")
public class Product {

    @TableId(type = IdType.AUTO)
    private Integer id;
    private String sku;
    private String name;
    private String unit;
    private BigDecimal costPrice;
    private BigDecimal salePrice;
    private Integer stock;

    public Product() {
    }

    public Product(Integer id, String sku, String name, String unit, BigDecimal costPrice, BigDecimal salePrice, Integer stock) {
        this.id = id;
        this.sku = sku;
        this.name = name;
        this.unit = unit;
        this.costPrice = costPrice;
        this.salePrice = salePrice;
        this.stock = stock;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getSku() {
        return sku;
    }

    public void setSku(String sku) {
        this.sku = sku;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getUnit() {
        return unit;
    }

    public void setUnit(String unit) {
        this.unit = unit;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getSalePrice() {
        return salePrice;
    }

    public void setSalePrice(BigDecimal salePrice) {
        this.salePrice = salePrice;
    }

    public Integer getStock() {
        return stock;
    }

    public void setStock(Integer stock) {
        this.stock = stock;
    }
}
