package com.example.inventory.service;

import cn.aifei.core.Path;
import com.example.inventory.model.StockChangeForm;
import com.example.inventory.model.StockRecord;
import com.example.inventory.store.InventoryStore;

@Path("/sales")
public class SaleService {

    public StockRecord create(StockChangeForm form) {
        return InventoryStore.sale(form.getProductId(), form.getQuantity(), form.getRemark());
    }
}
