package com.example.stored.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Embeddable
public class OrderItem {
    @NotNull(message = "Product is required")
    @Column(name = "product_id")
    private Long productId;
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    @Column(name = "unit_price")
    private Double unitPrice;

    public OrderItem() {}
    public OrderItem(Long productId, Integer quantity, Double unitPrice)

    { this.productId = productId;
        this.quantity = quantity;
        this.unitPrice = unitPrice; }

    public Long getProductId()
    { return productId; }


    public void setProductId(Long productId)
    { this.productId = productId; }


    public Integer getQuantity()
    { return quantity; }


    public void setQuantity(Integer quantity)
    { this.quantity = quantity; }


    public Double getUnitPrice()
    { return unitPrice; }
    public void setUnitPrice(Double unitPrice)


    { this.unitPrice = unitPrice; }
    public double getLineTotal()
    { return (unitPrice == null ? 0 : unitPrice) * (quantity == null ? 0 : quantity); }
}
