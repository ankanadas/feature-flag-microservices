package com.demo.productservice.repository;

import com.demo.productservice.model.Product;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class ProductRepository {
    private final ConcurrentHashMap<String, Product> products = new ConcurrentHashMap<>();

    @PostConstruct
    public void init() {
        // Seed data
        save(new Product(
            UUID.randomUUID().toString(),
            "Laptop Pro",
            "High-performance laptop for professionals",
            new BigDecimal("1299.99"),
            "Electronics",
            Arrays.asList("laptop", "computer", "professional"),
            "https://example.com/images/laptop-pro.jpg"
        ));

        save(new Product(
            UUID.randomUUID().toString(),
            "Wireless Mouse",
            "Ergonomic wireless mouse",
            new BigDecimal("29.99"),
            "Accessories",
            Arrays.asList("mouse", "wireless", "ergonomic"),
            "https://example.com/images/wireless-mouse.jpg"
        ));

        save(new Product(
            UUID.randomUUID().toString(),
            "USB-C Hub",
            "Multi-port USB-C hub with HDMI",
            new BigDecimal("49.99"),
            "Accessories",
            Arrays.asList("usb", "hub", "adapter"),
            "https://example.com/images/usb-hub.jpg"
        ));
    }

    public Product save(Product product) {
        products.put(product.getId(), product);
        return product;
    }

    public Optional<Product> findById(String id) {
        return Optional.ofNullable(products.get(id));
    }

    public List<Product> findAll() {
        return new ArrayList<>(products.values());
    }
}
