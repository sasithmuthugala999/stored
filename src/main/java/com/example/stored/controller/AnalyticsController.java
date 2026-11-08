package com.example.stored.controller;

import com.example.stored.service.StoreService;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api/analytics")
@CrossOrigin

public class AnalyticsController {
    private final StoreService storeService;
    public AnalyticsController(StoreService storeService)
    { this.storeService = storeService; }



    @GetMapping public Map<String, Object> analytics()
    { return storeService.analytics(); }



    @GetMapping("/reorder-suggestions")
    public java.util.List<Map<String, Object>> reorderSuggestions() {
        return storeService.reorderSuggestions();
    }



    @GetMapping("/freshness-plan")
    public java.util.List<Map<String, Object>> freshnessPlan() {
        return storeService.freshnessPlan();
    }



    @GetMapping("/cashier-focus")
    public java.util.List<Map<String, Object>> cashierFocus() {
        return storeService.cashierFocus();
    }
}
