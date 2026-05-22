package com.example.springinventory.service;

import com.example.springinventory.model.Product;
import com.example.springinventory.model.ProductForm;
import com.example.springinventory.model.StockRecord;
import com.example.springinventory.repository.ProductRepository;
import com.example.springinventory.repository.StockRecordRepository;
import com.example.springinventory.web.ApiException;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventoryService {

    private final ProductRepository productRepository;
    private final StockRecordRepository stockRecordRepository;

    public InventoryService(ProductRepository productRepository, StockRecordRepository stockRecordRepository) {
        this.productRepository = productRepository;
        this.stockRecordRepository = stockRecordRepository;
    }

    @Transactional
    public void initSeedData() {
        if (productRepository.count() > 0) {
            return;
        }
        Product product = createProduct(new ProductForm(
                "SKU-KEYBOARD-001",
                "Mechanical Keyboard",
                "piece",
                new BigDecimal("180.00"),
                new BigDecimal("299.00")
        ));
        purchase(product.id(), 20, "initial stock");
    }

    public List<Product> listProducts(String keyword) {
        return productRepository.findAll(keyword);
    }

    public Product getProduct(int id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found: " + id));
    }

    public Product createProduct(ProductForm form) {
        requireProduct(form);
        return productRepository.create(form);
    }

    public Product updateProduct(int id, ProductForm form) {
        requireProduct(form);
        getProduct(id);
        return productRepository.update(id, form);
    }

    public void deleteProduct(int id) {
        Product product = getProduct(id);
        if (product.stock() != 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Only products with zero stock can be deleted");
        }
        productRepository.deleteById(id);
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
        if (product.stock() < quantity) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Insufficient stock");
        }
        return changeStock(productId, "OUT", quantity, remark);
    }

    public List<StockRecord> listRecords(Integer productId) {
        return stockRecordRepository.findAll(productId);
    }

    private StockRecord changeStock(int productId, String type, int quantity, String remark) {
        Product product = getProduct(productId);
        if (quantity <= 0) {
            throw new ApiException(HttpStatus.BAD_REQUEST, "Quantity must be greater than 0");
        }
        int delta = "IN".equals(type) ? quantity : -quantity;
        int stockAfter = product.stock() + delta;
        productRepository.updateStock(productId, stockAfter);
        return stockRecordRepository.create(productId, type, quantity, stockAfter, remark);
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
