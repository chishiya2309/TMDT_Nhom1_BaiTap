package com.nhom1.miniecommerce.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertIterableEquals;
import static org.mockito.Mockito.when;

import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.ProductOrigin;
import com.nhom1.miniecommerce.domain.Seller;
import com.nhom1.miniecommerce.domain.StoreType;
import com.nhom1.miniecommerce.dto.ProductResponse;
import com.nhom1.miniecommerce.repository.ProductRepository;
import com.nhom1.miniecommerce.repository.SellerRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProductServiceTest {
    @Mock
    private ProductRepository productRepository;

    @Mock
    private SellerRepository sellerRepository;

    @Test
    void recommendationsReturnSameCategoryAndSameSellerWithoutCurrentProduct() {
        Product current = product("p1", "s1", "Fashion");
        Product sameCategory = product("p2", "s2", "Fashion");
        Product sameSeller = product("p3", "s1", "Electronics");

        when(productRepository.findById("p1")).thenReturn(Optional.of(current));
        when(productRepository.findByCategory("Fashion")).thenReturn(List.of(current, sameCategory));
        when(productRepository.findBySellerId("s1")).thenReturn(List.of(current, sameSeller));
        when(sellerRepository.findById("s2")).thenReturn(Optional.of(seller("s2")));
        when(sellerRepository.findById("s1")).thenReturn(Optional.of(seller("s1")));

        ProductService productService = new ProductService(productRepository, sellerRepository);

        List<ProductResponse> responses = productService.recommendations("p1");

        assertEquals(2, responses.size());
        assertIterableEquals(List.of("p2", "p3"), responses.stream().map(ProductResponse::id).toList());
    }

    private Product product(String id, String sellerId, String category) {
        Product product = new Product("Product " + id, new BigDecimal("100000"), sellerId,
                ProductOrigin.DOMESTIC, category, "/assets/product.svg");
        product.setId(id);
        return product;
    }

    private Seller seller(String id) {
        Seller seller = new Seller("Seller " + id, StoreType.FREEMIUM);
        seller.setId(id);
        return seller;
    }
}
