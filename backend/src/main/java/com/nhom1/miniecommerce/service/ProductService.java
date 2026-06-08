package com.nhom1.miniecommerce.service;

import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.Seller;
import com.nhom1.miniecommerce.dto.ProductResponse;
import com.nhom1.miniecommerce.exception.ApiException;
import com.nhom1.miniecommerce.repository.ProductRepository;
import com.nhom1.miniecommerce.repository.SellerRepository;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final SellerRepository sellerRepository;

    public ProductService(ProductRepository productRepository, SellerRepository sellerRepository) {
        this.productRepository = productRepository;
        this.sellerRepository = sellerRepository;
    }

    public List<ProductResponse> findAll() {
        return productRepository.findAll().stream()
                .sorted(Comparator.comparing(Product::getName))
                .map(this::toResponse)
                .toList();
    }

    public ProductResponse findById(String id) {
        return toResponse(findProduct(id));
    }

    public List<ProductResponse> recommendations(String productId) {
        Product current = findProduct(productId);
        Map<String, Product> unique = new LinkedHashMap<>();

        productRepository.findByCategory(current.getCategory()).forEach(product -> {
            if (!product.getId().equals(current.getId())) {
                unique.put(product.getId(), product);
            }
        });

        productRepository.findBySellerId(current.getSellerId()).forEach(product -> {
            if (!product.getId().equals(current.getId())) {
                unique.put(product.getId(), product);
            }
        });

        return unique.values().stream()
                .limit(6)
                .map(this::toResponse)
                .toList();
    }

    private Product findProduct(String id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Product not found"));
    }

    private ProductResponse toResponse(Product product) {
        Seller seller = sellerRepository.findById(product.getSellerId())
                .orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "Seller not found"));
        return ProductResponse.from(product, seller);
    }
}
