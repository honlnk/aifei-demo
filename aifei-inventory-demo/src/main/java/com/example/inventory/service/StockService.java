package com.example.inventory.service;

import cn.aifei.core.Path;
import com.example.inventory.model.StockRecord;
import com.example.inventory.store.InventoryStore;
import java.util.List;

@Path("/stock")
public class StockService {

    public List<StockRecord> movements(Integer productId) {
        return InventoryStore.listRecords(productId);
    }
}
