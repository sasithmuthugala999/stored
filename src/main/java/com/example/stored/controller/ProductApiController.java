package com.example.stored.controller;

import com.example.stored.model.Product;
import com.example.stored.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/products")
@CrossOrigin


public class ProductApiController {
    private final StoreService storeService;
    public ProductApiController(StoreService storeService)
    { this.storeService = storeService; }


    @GetMapping public List<Product> all()
    { return storeService.getProducts(); }


    @GetMapping("/{id}") public Product one(@PathVariable Long id)
    { return storeService.getProduct(id); }


    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Product create(@Valid @RequestBody Product product)
    { return storeService.createProduct(product); }


    @PutMapping("/{id}") public Product update(@PathVariable Long id, @Valid @RequestBody Product product)
    { return storeService.updateProduct(id, product); }


    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { storeService.deleteProduct(id); }
}
