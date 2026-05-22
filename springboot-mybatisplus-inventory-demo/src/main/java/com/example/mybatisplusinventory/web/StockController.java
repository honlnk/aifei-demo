package com.example.mybatisplusinventory.web;

import com.example.mybatisplusinventory.model.StockChangeForm;
import com.example.mybatisplusinventory.model.StockRecord;
import com.example.mybatisplusinventory.service.InventoryService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class StockController {

    private final InventoryService inventoryService;

    public StockController(InventoryService inventoryService) {
        this.inventoryService = inventoryService;
    }

    @PostMapping("/api/purchases")
    public ApiResult<StockRecord> purchase(@RequestBody StockChangeForm form) {
        return ApiResult.ok(inventoryService.purchase(form.productId(), form.quantity(), form.remark()));
    }

    @PostMapping("/api/sales")
    public ApiResult<StockRecord> sale(@RequestBody StockChangeForm form) {
        return ApiResult.ok(inventoryService.sale(form.productId(), form.quantity(), form.remark()));
    }

    @GetMapping("/api/stock-records")
    public ApiResult<List<StockRecord>> records(@RequestParam(required = false) Integer productId) {
        return ApiResult.ok(inventoryService.listRecords(productId));
    }
}
