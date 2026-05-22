package com.example.inventory.service;

import cn.aifei.core.Para;
import cn.aifei.core.Path;
import com.example.inventory.model.Product;
import com.example.inventory.model.ProductForm;
import com.example.inventory.store.InventoryStore;
import com.example.inventory.web.ApiResult;
import java.util.List;

@Path("/products")
public class ProductService {

    public List<Product> index(String keyword) {
        return InventoryStore.listProducts(keyword);
    }

    public Product get(@Para(path = true) int id) {
        return InventoryStore.getProduct(id);
    }

    public Product create(ProductForm form) {
        return InventoryStore.createProduct(form);
    }

    public Product update(@Para(path = true) int id, @Para(name = "", match = false) ProductForm form) {
        return InventoryStore.updateProduct(id, form);
    }

    public ApiResult<Void> delete(@Para(path = true) int id) {
        InventoryStore.deleteProduct(id);
        return ApiResult.ok("Product deleted", null);
    }
}
