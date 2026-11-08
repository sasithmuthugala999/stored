package com.example.stored.config;

import com.example.stored.model.*;
import com.example.stored.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class DataInitializer implements CommandLineRunner {
    private final UserRepository userRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StoreOrderRepository orderRepository;
    private final StaffMemberRepository staffRepository;

    public DataInitializer(UserRepository userRepository, SupplierRepository supplierRepository, ProductRepository productRepository,
                           StoreOrderRepository orderRepository, StaffMemberRepository staffRepository) {
        this.userRepository = userRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.staffRepository = staffRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() == 0) {
            userRepository.save(new User(null, "Store Admin", "admin@stored.lk", "admin123", "ADMIN"));
            userRepository.save(new User(null, "Store Staff", "staff@stored.lk", "staff123", "STAFF"));
        }
        if (supplierRepository.count() == 0) {
            Supplier s1 = supplierRepository.save(new Supplier(null, "Ceylon Premium Supplies", "Nimal Perera", "orders@ceylonsupplies.lk", "0771234567", "Colombo", "ACTIVE"));
            Supplier s2 = supplierRepository.save(new Supplier(null, "Elite Retail Distributors", "Ayesha Fernando", "sales@eliteretail.lk", "0717778899", "Kandy", "ACTIVE"));
            productRepository.save(new Product(null, "Fresh Carrot Pack", "Vegetables", 420.00, 18, 12, s1.getId(), "VG-CARROT-01"));
            productRepository.save(new Product(null, "Organic Green Leaves", "Vegetables", 260.00, 7, 10, s1.getId(), "VG-GREENS-02"));
            productRepository.save(new Product(null, "Crispy Potato Chips", "Snacks", 380.00, 28, 8, s2.getId(), "SN-CHIPS-03"));
            productRepository.save(new Product(null, "Royal Basmati Rice 5kg", "Grocery", 2850.00, 32, 8, s1.getId(), "GR-RICE-5KG"));
            orderRepository.save(new StoreOrder(null, "Walk-in Customer", "", "COMPLETED", java.time.LocalDateTime.now(), List.of(new OrderItem(1L, 2, 420.00), new OrderItem(2L, 1, 260.00))));
        }
        if (staffRepository.count() == 0) {
            staffRepository.save(new StaffMember(null, "Kavindu Silva", "STF-1001", "Cashier", "0774567890", "Morning", "ACTIVE"));
            staffRepository.save(new StaffMember(null, "Dinithi Perera", "STF-1002", "Shelf Assistant", "0713334455", "Evening", "ACTIVE"));
        }
    }
}
