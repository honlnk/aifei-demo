package com.example.springinventory.web;

import com.example.springinventory.model.Product;
import com.example.springinventory.model.ProductForm;
import com.example.springinventory.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final InventoryService inventoryService;

    public ProductController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @GetMapping
    public ApiResult<List<Product>> list(@RequestParam(required = false) String keyword) {
        return ApiResult.ok(inventoryService.listProducts(keyword));
    }

    @GetMapping("/{id}")
    public ApiResult<Product> get(@PathVariable int id) {
        return ApiResult.ok(inventoryService.getProduct(id));
    }

    @PostMapping
    public ApiResult<Product> create(@RequestBody ProductForm form) {
        return ApiResult.ok(inventoryService.createProduct(form));
    }

    @PutMapping("/{id}")
    public ApiResult<Product> update(@PathVariable int id, @RequestBody ProductForm form) {
        return ApiResult.ok(inventoryService.updateProduct(id, form));
    }

    @DeleteMapping("/{id}")
    public ApiResult<Void> delete(@PathVariable int id) {
        inventoryService.deleteProduct(id);
        return ApiResult.ok(null);
    }
}
