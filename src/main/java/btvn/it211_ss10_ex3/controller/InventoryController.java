package btvn.it211_ss10_ex3.controller;

import btvn.it211_ss10_ex3.dto.*;
import btvn.it211_ss10_ex3.service.InventoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class InventoryController {

    @Autowired
    private InventoryService inventoryService;

    @PostMapping("/products")
    public ResponseEntity<?> createProduct(@RequestBody ProductRequest req) {
        return ResponseEntity.ok(inventoryService.createProduct(req));
    }

    @PostMapping("/keepers")
    public ResponseEntity<?> createKeeper(@RequestBody KeeperRequest req) {
        return ResponseEntity.ok(inventoryService.createKeeper(req));
    }

    @PostMapping("/inventory/import")
    public ResponseEntity<?> importStock(@RequestBody InventoryRequest req) {
        try {
            return ResponseEntity.ok(inventoryService.importStock(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/inventory/export")
    public ResponseEntity<?> exportStock(@RequestBody InventoryRequest req) {
        try {
            return ResponseEntity.ok(inventoryService.exportStock(req));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @GetMapping("/inventory/low-stock")
    public ResponseEntity<?> checkLowStock() {
        return ResponseEntity.ok(inventoryService.getLowStockAlert());
    }
}