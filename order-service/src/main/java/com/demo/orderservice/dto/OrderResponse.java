package com.demo.orderservice.dto;

import com.demo.orderservice.model.Order;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderResponse {
    private String id;
    private String userId;
    private String productId;
    private int quantity;
    private BigDecimal totalPrice;
    private boolean expressCheckout;
    private LocalDateTime createdAt;

    public OrderResponse() {
    }

    public static OrderResponse fromOrder(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setUserId(order.getUserId());
        response.setProductId(order.getProductId());
        response.setQuantity(order.getQuantity());
        response.setTotalPrice(order.getTotalPrice());
        response.setExpressCheckout(order.isExpressCheckout());
        response.setCreatedAt(order.getCreatedAt());
        return response;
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
