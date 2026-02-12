package com.demo.productservice.service;

import com.demo.productservice.dto.ProductResponse;
import com.demo.productservice.exception.ProductNotFoundException;
import com.demo.productservice.model.Product;
import com.demo.productservice.repository.ProductRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final FeatureFlagService featureFlagService;

    public ProductService(ProductRepository productRepository, FeatureFlagService featureFlagService) {
        this.productRepository = productRepository;
        this.featureFlagService = featureFlagService;
    }

    public ProductResponse getProductById(String id, String userId) {
        Product product = productRepository.findById(id)
            .orElseThrow(() -> new ProductNotFoundException(id));
        
        boolean enhanced = evaluateEnhancedDisplay(userId);
        return ProductResponse.fromProduct(product, enhanced);
    }

    public List<ProductResponse> getAllProducts(String userId) {
        boolean enhanced = evaluateEnhancedDisplay(userId);
        
        return productRepository.findAll().stream()
            .map(product -> ProductResponse.fromProduct(product, enhanced))
            .collect(Collectors.toList());
    }

    private boolean evaluateEnhancedDisplay(String userId) {
        if (userId == null || userId.isEmpty()) {
            return false;
        }
        return featureFlagService.isEnhancedDisplayEnabled(userId);
    }
}
