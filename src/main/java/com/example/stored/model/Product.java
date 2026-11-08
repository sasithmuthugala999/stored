package com.example.stored.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "products")
public class Product {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank(message = "Product name is required")
    private String name;
    @NotBlank(message = "Category is required")
    private String category;
    @NotNull(message = "Price is required")
    @Min(value = 0, message = "Price cannot be negative")
    private Double price;
    @NotNull(message = "Stock is required")
    @Min(value = 0, message = "Stock cannot be negative")
    private Integer stock;
    @Column(name = "reorder_level")
    @Min(value = 0, message = "Reorder level cannot be negative")
    private Integer reorderLevel;
    @Column(name = "supplier_id")
    private Long supplierId;
    private String sku;

    public Product() {}
    public Product(Long id, String name, String category, Double price, Integer stock, Integer reorderLevel, Long supplierId, String sku) {
        this.id = id; this.name = name; this.category = category; this.price = price; this.stock = stock; this.reorderLevel = reorderLevel; this.supplierId = supplierId; this.sku = sku;
    }
    public Long getId()
    { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName()
    { return name; } public void setName(String name)
    { this.name = name; }

    public String getCategory()
    { return category; }
    public void setCategory(String category)
    { this.category = category; }


    public Double getPrice()
    { return price; } public void setPrice(Double price)
    { this.price = price; }


    public Integer getStock()
    { return stock; }


    public void setStock(Integer stock)
    { this.stock = stock; }


    public Integer getReorderLevel()
    { return reorderLevel; }


    public void setReorderLevel(Integer reorderLevel)
    { this.reorderLevel = reorderLevel; }


    public Long getSupplierId()
    { return supplierId; }


    public void setSupplierId(Long supplierId)
    { this.supplierId = supplierId; }


    public String getSku()
    { return sku; }


    public void setSku(String sku)
    { this.sku = sku; }


    public double getInventoryValue()
    { return (price == null ? 0 : price) * (stock == null ? 0 : stock); }


    public boolean isLowStock()
    { return stock != null && reorderLevel != null && stock <= reorderLevel; }
}
