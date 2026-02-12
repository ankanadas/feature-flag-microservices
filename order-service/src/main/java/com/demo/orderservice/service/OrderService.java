package com.demo.orderservice.service;

import com.demo.orderservice.client.ServiceClient;
import com.demo.orderservice.dto.OrderRequest;
import com.demo.orderservice.exception.OrderNotFoundException;
import com.demo.orderservice.model.Order;
import com.demo.orderservice.repository.OrderRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
public class OrderService {
    private static final Logger logger = LoggerFactory.getLogger(OrderService.class);

    private final OrderRepository orderRepository;
    private final ServiceClient serviceClient;
    private final FeatureFlagService featureFlagService;

    public OrderService(OrderRepository orderRepository, 
                       ServiceClient serviceClient,
                       FeatureFlagService featureFlagService) {
        this.orderRepository = orderRepository;
        this.serviceClient = serviceClient;
        this.featureFlagService = featureFlagService;
    }

    public Order createOrder(OrderRequest request) {
        // Validate user exists
        validateUser(request.getUserId());
        
        // Validate product exists and get price
        Map<String, Object> product = validateProduct(request.getProductId());
        
        // Evaluate express checkout flag
        boolean expressCheckout = evaluateExpressCheckout(request.getUserId());
        
        // Process order based on checkout type
        Order order;
        if (expressCheckout) {
            order = processExpressCheckout(request, product);
        } else {
            order = processStandardCheckout(request, product);
        }
        
        return orderRepository.save(order);
    }

    public Order getOrderById(String id) {
        return orderRepository.findById(id)
            .orElseThrow(() -> new OrderNotFoundException(id));
    }

    private void validateUser(String userId) {
        logger.info("Validating user: {}", userId);
        serviceClient.getUserById(userId);
    }

    private Map<String, Object> validateProduct(String productId) {
        logger.info("Validating product: {}", productId);
        return serviceClient.getProductById(productId);
    }

    private boolean evaluateExpressCheckout(String userId) {
        return featureFlagService.isExpressCheckoutEnabled(userId);
    }

    private Order processStandardCheckout(OrderRequest request, Map<String, Object> product) {
        logger.info("Processing standard checkout for user: {}", request.getUserId());
        
        // Standard checkout: full validation
        BigDecimal price = new BigDecimal(product.get("price").toString());
        BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(request.getQuantity()));
        
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setExpressCheckout(false);
        order.setCreatedAt(LocalDateTime.now());
        
        return order;
    }

    private Order processExpressCheckout(OrderRequest request, Map<String, Object> product) {
        logger.info("Processing express checkout for user: {}", request.getUserId());
        
        // Express checkout: simplified processing
        BigDecimal price = new BigDecimal(product.get("price").toString());
        BigDecimal totalPrice = price.multiply(BigDecimal.valueOf(request.getQuantity()));
        
        Order order = new Order();
        order.setId(UUID.randomUUID().toString());
        order.setUserId(request.getUserId());
        order.setProductId(request.getProductId());
        order.setQuantity(request.getQuantity());
        order.setTotalPrice(totalPrice);
        order.setExpressCheckout(true);
        order.setCreatedAt(LocalDateTime.now());
        
        return order;
    }
}
