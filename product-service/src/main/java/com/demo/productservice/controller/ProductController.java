package com.demo.productservice.controller;

import com.demo.productservice.dto.ProductResponse;
import com.demo.productservice.service.ProductService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
@Tag(name = "Product Service", description = "Product catalog API with feature flag support")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get product by ID", 
               description = "Returns product details. Enhanced display depends on feature flag for the user.")
    public ProductResponse getProductById(
            @PathVariable String id,
            @Parameter(description = "User ID for feature flag evaluation")
            @RequestParam(required = false) String userId) {
        return productService.getProductById(id, userId);
    }

    @GetMapping
    @Operation(summary = "Get all products",
               description = "Returns all products. Enhanced display depends on feature flag for the user.")
    public List<ProductResponse> getAllProducts(
            @Parameter(description = "User ID for feature flag evaluation")
            @RequestParam(required = false) String userId) {
        return productService.getAllProducts(userId);
    }
}
