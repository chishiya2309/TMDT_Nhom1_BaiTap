package com.nhom1.miniecommerce.repository;

import com.nhom1.miniecommerce.domain.Order;
import com.nhom1.miniecommerce.domain.OrderStatus;
import java.util.List;
import org.springframework.data.mongodb.repository.MongoRepository;

public interface OrderRepository extends MongoRepository<Order, String> {
    List<Order> findByFraudTrue();

    List<Order> findByFraudTrueAndStatus(OrderStatus status);

    long countByFraudTrue();
}
