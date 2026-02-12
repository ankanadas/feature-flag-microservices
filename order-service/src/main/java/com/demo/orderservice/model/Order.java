package com.demo.orderservice.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Order {
    private String id;
    private String userId;
    private String productId;
    private int quantity;
    private BigDecimal totalPrice;
    private boolean expressCheckout;
    private LocalDateTime createdAt;

    public Order() {
    }

    public Order(String id, String userId, String productId, int quantity, 
                 BigDecimal totalPrice, boolean expressCheckout, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.productId = productId;
        this.quantity = quantity;
        this.totalPrice = totalPrice;
        this.expressCheckout = expressCheckout;
        this.createdAt = createdAt;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public void setTotalPrice(BigDecimal totalPrice) {
        this.totalPrice = totalPrice;
    }

    public boolean isExpressCheckout() {
        return expressCheckout;
    }

    public void setExpressCheckout(boolean expressCheckout) {
        this.expressCheckout = expressCheckout;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
