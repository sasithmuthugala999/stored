package com.example.stored.controller;

import com.example.stored.model.StoreOrder;
import com.example.stored.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin


public class OrderApiController {
    private final StoreService storeService;
    public OrderApiController(StoreService storeService)
    { this.storeService = storeService; }

    @GetMapping public List<StoreOrder> all()
    { return storeService.getOrders(); }


    @GetMapping("/{id}") public StoreOrder one(@PathVariable Long id)
    { return storeService.getOrder(id); }


    @PostMapping @ResponseStatus(HttpStatus.CREATED) public StoreOrder create(@Valid @RequestBody StoreOrder order)
    { return storeService.createOrder(order); }


    @PatchMapping("/{id}/status") public StoreOrder status(@PathVariable Long id, @RequestBody Map<String, String> body)
    { return storeService.updateOrderStatus(id, body.getOrDefault("status", "PROCESSING")); }


    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { storeService.deleteOrder(id); }
}
