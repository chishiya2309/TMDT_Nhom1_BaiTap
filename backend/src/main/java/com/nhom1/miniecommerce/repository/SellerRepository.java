package com.nhom1.miniecommerce.repository;

import com.nhom1.miniecommerce.domain.Seller;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface SellerRepository extends MongoRepository<Seller, String> {
}
