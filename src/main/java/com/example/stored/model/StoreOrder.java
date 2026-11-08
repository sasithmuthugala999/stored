package com.example.stored.model;

import jakarta.persistence.*;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "store_orders")
public class StoreOrder {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Customer name is required")
    @Column(name = "customer_name")
    private String customerName;
    @Column(name = "customer_phone")
    private String customerPhone;
    private String status;
    @Column(name = "created_at")
    private LocalDateTime createdAt;
    @Valid
    @NotEmpty(message = "At least one item is required")
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "order_items", joinColumns = @JoinColumn(name = "order_id"))
    private List<OrderItem> items = new ArrayList<>();

    public StoreOrder() {}
    public StoreOrder(Long id, String customerName, String customerPhone, String status, LocalDateTime createdAt, List<OrderItem> items) {
        this.id = id;
        this.customerName = customerName;
        this.customerPhone = customerPhone;
        this.status = status;
        this.createdAt = createdAt;
        this.items = items;
    }
    public Long getId()
    { return id; }

    public void setId(Long id)
    { this.id = id; }

    public String getCustomerName()
    { return customerName; }

    public void setCustomerName(String customerName)
    { this.customerName = customerName; }

    public String getCustomerPhone()
    { return customerPhone; }

    public void setCustomerPhone(String customerPhone)
    { this.customerPhone = customerPhone; }

    public String getStatus()
    { return status; }

    public void setStatus(String status)
    { this.status = status; }

    public LocalDateTime getCreatedAt()
    { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt)
    { this.createdAt = createdAt; }

    public List<OrderItem> getItems()
    { return items; }

    public void setItems(List<OrderItem> items)
    { this.items = items; }

    public double getTotal()
    { return items == null ? 0 : items.stream().mapToDouble(OrderItem::getLineTotal).sum(); }
}
