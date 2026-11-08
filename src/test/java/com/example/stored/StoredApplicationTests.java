package com.example.stored;

import com.example.stored.dto.LoginRequest;
import com.example.stored.model.Product;
import com.example.stored.model.Supplier;
import com.example.stored.service.AuthService;
import com.example.stored.service.StoreService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class StoredApplicationTests {
    @Autowired private StoreService storeService;
    @Autowired private AuthService authService;

    @Test
    void contextLoads() { assertNotNull(storeService); }

    @Test
    void loginCreatesToken() {
        LoginRequest request = new LoginRequest();
        request.setEmail("admin@stored.lk");
        request.setPassword("admin123");
        assertNotNull(authService.login(request).getToken());
    }

    @Test
    void productCrudWorks() {
        Supplier supplier = storeService.createSupplier(new Supplier(null, "Test Supplier", "Tester", "test@supplier.lk", "0700000000", "Kandy", "ACTIVE"));
        Product product = storeService.createProduct(new Product(null, "Test Product", "Test", 100.0, 5, 2, supplier.getId(), "T-001"));
        assertTrue(product.getId() > 0);
        product.setStock(10);
        storeService.updateProduct(product.getId(), product);
        assertEquals(10, storeService.getProduct(product.getId()).getStock());
        storeService.deleteProduct(product.getId());
        assertFalse(storeService.getProducts().stream().anyMatch(p -> p.getId().equals(product.getId())));
    }
}
