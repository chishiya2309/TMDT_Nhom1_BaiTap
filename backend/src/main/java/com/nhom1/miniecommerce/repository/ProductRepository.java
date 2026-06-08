package com.nhom1.miniecommerce.repository;

import com.nhom1.miniecommerce.domain.Product;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface ProductRepository extends MongoRepository<Product, String> {
    List<Product> findByCategory(String category);

    List<Product> findBySellerId(String sellerId);
}
