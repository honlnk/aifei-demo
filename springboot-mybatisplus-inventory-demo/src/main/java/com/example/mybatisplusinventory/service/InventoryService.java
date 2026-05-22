package com.example.mybatisplusinventory.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.example.mybatisplusinventory.mapper.ProductMapper;
import com.example.mybatisplusinventory.mapper.StockRecordMapper;
import com.example.mybatisplusinventory.model.Product;
import com.example.mybatisplusinventory.model.ProductForm;
import com.example.mybatisplusinventory.model.StockRecord;
import com.example.mybatisplusinventory.web.ApiException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final ProductMapper productMapper;
    private final StockRecordMapper stockRecordMapper;

    public InventoryService(ProductMapper productMapper, StockRecordMapper stockRecordMapper) {
        this.productMapper = productMapper;
        this.stockRecordMapper = stockRecordMapper;
    }

    @Transactional
    public void initSeedData() {
        if (productMapper.selectCount(null) > 0) {
            return;
        }
        Product product = createProduct(new ProductForm(
                "SKU-KEYBOARD-001",
                "Mechanical Keyboard",
                "piece",
                new BigDecimal("180.00"),
                new BigDecimal("299.00")
        ));
        purchase(product.getId(), 20, "initial stock");
    }

    public List<Product> listProducts(String keyword) {
        LambdaQueryWrapper<Product> query = Wrappers.lambdaQuery(Product.class).orderByAsc(Product::getId);
        if (!isBlank(keyword)) {
            String value = keyword.trim();
            query.and(wrapper -> wrapper.like(Product::getSku, value).or().like(Product::getName, value));
        }
        return productMapper.selectList(query);
    }

    public Product getProduct(int id) {
        Product product = productMapper.selectById(id);
        if (product == null) {
            throw new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + id);
        }
        return product;
    }

    public Product createProduct(ProductForm form) {
        requireProduct(form);
        Product product = new Product();
        product.setSku(form.sku());
        product.setName(form.name());
        product.setUnit(form.unit());
        product.setCostPrice(form.costPrice());
        product.setSalePrice(form.salePrice());
        product.setStock(0);
        productMapper.insert(product);
        return getProduct(product.getId());
    }

    public Product updateProduct(int id, ProductForm form) {
        requireProduct(form);
        getProduct(id);
        Product product = new Product();
        product.setId(id);
        product.setSku(form.sku());
        product.setName(form.name());
        product.setUnit(form.unit());
        product.setCostPrice(form.costPrice());
        product.setSalePrice(form.salePrice());
        productMapper.updateById(product);
        return getProduct(id);
    }

    public void deleteProduct(int id) {
        Product product = getProduct(id);
        if (product.getStock() != 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only products with zero stock can be deleted");
        }
        productMapper.deleteById(id);
    }

    @Transactional
    public StockRecord purchase(int productId, int quantity, String remark) {
        return changeStock(productId, "IN", quantity, remark);
    }

    @Transactional
    public StockRecord sale(int productId, int quantity, String remark) {
        Product product = getProduct(productId);
        if (quantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
        }
        if (product.getStock() < quantity) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock");
        }
        return changeStock(productId, "OUT", quantity, remark);
    }

    public List<StockRecord> listRecords(Integer productId) {
        LambdaQueryWrapper<StockRecord> query = Wrappers.lambdaQuery(StockRecord.class).orderByAsc(StockRecord::getId);
        if (productId != null) {
            query.eq(StockRecord::getProductId, productId);
        }
        return stockRecordMapper.selectList(query);
    }

    private StockRecord changeStock(int productId, String type, int quantity, String remark) {
        Product product = getProduct(productId);
        if (quantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
        }
        int delta = "IN".equals(type) ? quantity : -quantity;
        int stockAfter = product.getStock() + delta;
        Product update = new Product();
        update.setId(productId);
        update.setStock(stockAfter);
        productMapper.updateById(update);

        StockRecord record = new StockRecord();
        record.setProductId(productId);
        record.setType(type);
        record.setQuantity(quantity);
        record.setStockAfter(stockAfter);
        record.setRemark(remark);
        record.setCreatedAt(LocalDateTime.now());
        stockRecordMapper.insert(record);
        return stockRecordMapper.selectById(record.getId());
    }

    private void requireProduct(ProductForm form) {
        if (form == null || isBlank(form.sku()) || isBlank(form.name()) || isBlank(form.unit())) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "sku, name and unit are required");
        }
        if (form.costPrice() == null || form.salePrice() == null) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "costPrice and salePrice are required");
        }
    }

    private boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
