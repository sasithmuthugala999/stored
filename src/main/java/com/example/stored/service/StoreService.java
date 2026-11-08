package com.example.stored.service;

import com.example.stored.exception.ApiException;
import com.example.stored.model.*;
import com.example.stored.repository.*;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class StoreService {
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StoreOrderRepository orderRepository;
    private final StaffMemberRepository staffRepository;

    public StoreService(SupplierRepository supplierRepository, ProductRepository productRepository,
                        StoreOrderRepository orderRepository, StaffMemberRepository staffRepository) {


        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.orderRepository = orderRepository;
        this.staffRepository = staffRepository;
    }

    public List<Supplier> getSuppliers()
    { return supplierRepository.findAll().stream().sorted(Comparator.comparing(Supplier::getId)).toList(); }

    public Supplier getSupplier(Long id)
    { return supplierRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Supplier not found")); }

    public Supplier createSupplier(Supplier supplier) { if (supplier.getStatus() == null || supplier.getStatus().isBlank()) supplier.setStatus("ACTIVE");
        return supplierRepository.save(supplier); }

    public Supplier updateSupplier(Long id, Supplier supplier) { Supplier existing = getSupplier(id); existing.setName(supplier.getName()); existing.setContactPerson(supplier.getContactPerson()); existing.setEmail(supplier.getEmail()); existing.setPhone(supplier.getPhone()); existing.setAddress(supplier.getAddress()); existing.setStatus(supplier.getStatus());
        return supplierRepository.save(existing); }

    public void deleteSupplier(Long id) { if (productRepository.existsBySupplierId(id)) throw new ApiException(HttpStatus.CONFLICT, "Supplier is connected to products"); supplierRepository.delete(getSupplier(id)); }


    public List<Product> getProducts()
    { return productRepository.findAll().stream().sorted(Comparator.comparing(Product::getId)).toList(); }

    public Product getProduct(Long id)
    { return productRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found")); }

    public Product createProduct(Product product) { validateSupplier(product.getSupplierId()); if (product.getReorderLevel() == null) product.setReorderLevel(5);
        return productRepository.save(product); }

    public Product updateProduct(Long id, Product product) { validateSupplier(product.getSupplierId()); Product existing = getProduct(id); existing.setName(product.getName()); existing.setCategory(product.getCategory()); existing.setPrice(product.getPrice()); existing.setStock(product.getStock()); existing.setReorderLevel(product.getReorderLevel()); existing.setSupplierId(product.getSupplierId()); existing.setSku(product.getSku());
        return productRepository.save(existing); }

    public void deleteProduct(Long id) { productRepository.delete(getProduct(id)); }

    public List<StoreOrder> getOrders()
    { return orderRepository.findAll().stream().sorted(Comparator.comparing(StoreOrder::getId).reversed()).toList(); }

    public StoreOrder getOrder(Long id)
    { return orderRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Order not found")); }

    @Transactional
    public StoreOrder createOrder(StoreOrder order) {
        order.setCreatedAt(LocalDateTime.now());
        if (order.getStatus() == null || order.getStatus().isBlank()) order.setStatus("PROCESSING");
        for (OrderItem item : order.getItems()) {
            Product product = getProduct(item.getProductId());
            if (product.getStock() < item.getQuantity()) throw new ApiException(HttpStatus.CONFLICT, product.getName() + " stock is not enough");
            item.setUnitPrice(product.getPrice());
            product.setStock(product.getStock() - item.getQuantity());
            productRepository.save(product);
        }
        return orderRepository.save(order);
    }
    public StoreOrder updateOrderStatus(Long id, String status) { StoreOrder order = getOrder(id); order.setStatus(status);
        return orderRepository.save(order); }

    public void deleteOrder(Long id) { orderRepository.delete(getOrder(id)); }

    public List<StaffMember> getStaff()
    { return staffRepository.findAll().stream().sorted(Comparator.comparing(StaffMember::getId)).toList(); }

    public StaffMember getStaffMember(Long id)
    { return staffRepository.findById(id).orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Staff member not found")); }

    public StaffMember createStaff(StaffMember member) { if (member.getStatus() == null || member.getStatus().isBlank()) member.setStatus("ACTIVE"); if (member.getShift() == null || member.getShift().isBlank()) member.setShift("General");
        return staffRepository.save(member); }

    public StaffMember updateStaff(Long id, StaffMember member) { StaffMember existing = getStaffMember(id); existing.setName(member.getName()); existing.setEmployeeCode(member.getEmployeeCode()); existing.setRole(member.getRole()); existing.setPhone(member.getPhone()); existing.setShift(member.getShift()); existing.setStatus(member.getStatus());
        return staffRepository.save(existing); }

    public void deleteStaff(Long id) { staffRepository.delete(getStaffMember(id)); }

    public List<Map<String, Object>> cashierFocus() {
        List<Product> products = getProducts(); List<StoreOrder> orders = getOrders(); List<StaffMember> staff = getStaff();
        List<Map<String, Object>> list = new ArrayList<>();
        Map<String, Object> queue = new LinkedHashMap<>(); queue.put("title", "Billing queue"); queue.put("value", orders.stream().filter(o -> !"COMPLETED".equalsIgnoreCase(o.getStatus())).count()); queue.put("note", "Open orders waiting for cashier attention"); list.add(queue);
        Map<String, Object> shelf = new LinkedHashMap<>(); shelf.put("title", "Quick shelf check"); shelf.put("value", products.stream().filter(Product::isLowStock).count()); shelf.put("note", "Items to confirm before the next customer rush"); list.add(shelf);
        Map<String, Object> team = new LinkedHashMap<>(); team.put("title", "Active staff"); team.put("value", staff.stream().filter(s -> "ACTIVE".equalsIgnoreCase(s.getStatus())).count()); team.put("note", "Team members available for today operations"); list.add(team);
        return list;
    }

    public Map<String, Object> analytics() {
        List<Product> products = getProducts(); List<StoreOrder> orders = getOrders();
        Map<String, Object> data = new LinkedHashMap<>();
        data.put("products", products.size()); data.put("suppliers", supplierRepository.count()); data.put("orders", orders.size()); data.put("staff", staffRepository.count());
        data.put("lowStock", products.stream().filter(Product::isLowStock).count());
        data.put("inventoryValue", products.stream().mapToDouble(Product::getInventoryValue).sum());
        data.put("salesValue", orders.stream().mapToDouble(StoreOrder::getTotal).sum());
        return data;
    }

    public List<Map<String, Object>> reorderSuggestions() {
        return getProducts().stream().filter(Product::isLowStock).map(product -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productId", product.getId()); item.put("productName", product.getName()); item.put("category", product.getCategory()); item.put("currentStock", product.getStock()); item.put("reorderLevel", product.getReorderLevel()); item.put("suggestedQuantity", Math.max(10, product.getReorderLevel() * 3 - product.getStock())); item.put("supplier", product.getSupplierId() == null ? "Not assigned" : getSupplier(product.getSupplierId()).getName()); item.put("priority", product.getStock() <= 2 ? "Urgent" : "Soon"); return item;
        }).toList();
    }

    public List<Map<String, Object>> freshnessPlan() {
        return getProducts().stream().sorted(Comparator.comparing(Product::getCategory).thenComparing(Product::getStock)).limit(8).map(product -> {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("productId", product.getId());
            item.put("productName", product.getName());
            item.put("category", product.getCategory());
            item.put("stock", product.getStock());
            String category = product.getCategory() == null ? "General" : product.getCategory().toLowerCase();
            if (category.contains("vegetable")) { item.put("action", "Front shelf display and same-day freshness check");
                item.put("badge", "Fresh zone"); }
            else if (category.contains("snack")) {
                item.put("action", "Place near checkout for fast moving sales"); item.put("badge", "Impulse shelf"); }
            else {
                item.put("action", "Rotate older stock forward and keep labels visible"); item.put("badge", "Daily rotation"); }
            return item;
        }).toList();
    }
    private void validateSupplier(Long supplierId) { if (supplierId != null) getSupplier(supplierId); }
}
