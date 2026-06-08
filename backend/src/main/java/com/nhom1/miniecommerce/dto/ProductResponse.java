package com.nhom1.miniecommerce.dto;

import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.ProductOrigin;
import com.nhom1.miniecommerce.domain.Seller;
import com.nhom1.miniecommerce.domain.StoreType;
import java.math.BigDecimal;

public record ProductResponse(
        String id,
        String name,
        BigDecimal price,
        String sellerId,
        String sellerName,
        StoreType storeType,
        ProductOrigin origin,
        String category,
        String imageUrl
) {
    public static ProductResponse from(Product product, Seller seller) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getSellerId(),
                seller.getName(),
                seller.getStoreType(),
                product.getOrigin(),
                product.getCategory(),
                product.getImageUrl()
        );
    }
}
