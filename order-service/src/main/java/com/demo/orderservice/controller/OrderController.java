package com.demo.orderservice.controller;

import com.demo.orderservice.dto.OrderRequest;
import com.demo.orderservice.dto.OrderResponse;
import com.demo.orderservice.model.Order;
import com.demo.orderservice.service.OrderService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
@Tag(name = "Order Service", description = "Order processing API with feature flag support")
public class OrderController {
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new order", 
               description = "Creates order with user and product validation. Express checkout depends on feature flag.")
    public OrderResponse createOrder(@RequestBody OrderRequest request) {
        Order order = orderService.createOrder(request);
        return OrderResponse.fromOrder(order);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public OrderResponse getOrderById(@PathVariable String id) {
        Order order = orderService.getOrderById(id);
        return OrderResponse.fromOrder(order);
    }
}
