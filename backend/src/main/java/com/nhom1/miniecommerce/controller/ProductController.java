package com.nhom1.miniecommerce.controller;

import com.nhom1.miniecommerce.dto.ProductResponse;
import com.nhom1.miniecommerce.service.ProductService;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @GetMapping
    public List<ProductResponse> findAll() {
        return productService.findAll();
    }

    @GetMapping("/{id}")
    public ProductResponse findById(@PathVariable String id) {
        return productService.findById(id);
    }

    @GetMapping("/{id}/recommendations")
    public List<ProductResponse> recommendations(@PathVariable String id) {
        return productService.recommendations(id);
    }
}
