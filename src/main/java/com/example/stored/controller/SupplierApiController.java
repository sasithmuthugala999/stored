package com.example.stored.controller;

import com.example.stored.model.Supplier;
import com.example.stored.service.StoreService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/suppliers")
@CrossOrigin


public class SupplierApiController {
    private final StoreService storeService;


    public SupplierApiController(StoreService storeService)
    { this.storeService = storeService; }

    @GetMapping public List<Supplier> all()
    { return storeService.getSuppliers(); }


    @GetMapping("/{id}") public Supplier one(@PathVariable Long id)
    { return storeService.getSupplier(id); }


    @PostMapping @ResponseStatus(HttpStatus.CREATED) public Supplier create(@Valid @RequestBody Supplier supplier)
    { return storeService.createSupplier(supplier); }


    @PutMapping("/{id}") public Supplier update(@PathVariable Long id, @Valid @RequestBody Supplier supplier)
    { return storeService.updateSupplier(id, supplier); }


    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void delete(@PathVariable Long id) { storeService.deleteSupplier(id); }
}
