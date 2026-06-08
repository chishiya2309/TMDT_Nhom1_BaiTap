package com.nhom1.miniecommerce.config;

import com.nhom1.miniecommerce.domain.AppUser;
import com.nhom1.miniecommerce.domain.Product;
import com.nhom1.miniecommerce.domain.ProductOrigin;
import com.nhom1.miniecommerce.domain.Role;
import com.nhom1.miniecommerce.domain.Seller;
import com.nhom1.miniecommerce.domain.StoreType;
import com.nhom1.miniecommerce.repository.ProductRepository;
import com.nhom1.miniecommerce.repository.SellerRepository;
import com.nhom1.miniecommerce.repository.UserRepository;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class DataSeeder {
    @Bean
    ApplicationRunner seedDemoData(UserRepository userRepository, SellerRepository sellerRepository,
                                   ProductRepository productRepository, PasswordEncoder passwordEncoder) {
        return args -> {
            if (userRepository.count() == 0) {
                String password = passwordEncoder.encode("password123");
                userRepository.saveAll(List.of(
                        new AppUser("admin", password, "Admin TMĐT", 120,
                                new BigDecimal("10000000"), false, Role.ADMIN),
                        new AppUser("buyer", password, "Người mua thường", 30,
                                new BigDecimal("10000000"), false, Role.BUYER),
                        new AppUser("subscriber", password, "Hội viên freeship", 45,
                                new BigDecimal("10000000"), true, Role.BUYER),
                        new AppUser("newbuyer", password, "Tài khoản mới", 0,
                                new BigDecimal("10000000"), false, Role.BUYER),
                        new AppUser("limited", password, "Ví BNPL thấp", 15,
                                new BigDecimal("500000"), false, Role.BUYER)
                ));
            }

            List<Seller> sellers = sellerRepository.findAll();
            if (sellers.isEmpty()) {
                sellers = sellerRepository.saveAll(List.of(
                        new Seller("Saigon Basics", StoreType.FREEMIUM),
                        new Seller("Global Premium Hub", StoreType.PREMIUM),
                        new Seller("Tech Corner", StoreType.FREEMIUM)
                ));
            }

            if (productRepository.count() == 0) {
                Seller localSeller = sellers.get(0);
                Seller globalSeller = sellers.get(1);
                Seller techSeller = sellers.get(2);

                productRepository.saveAll(List.of(
                        new Product("Áo khoác Local Street", new BigDecimal("420000"), localSeller.getId(),
                                ProductOrigin.DOMESTIC, "Fashion", "/assets/jacket.svg"),
                        new Product("Sneaker Canvas Việt", new BigDecimal("650000"), localSeller.getId(),
                                ProductOrigin.DOMESTIC, "Fashion", "/assets/sneaker.svg"),
                        new Product("Tai nghe Wireless Pro", new BigDecimal("1250000"), techSeller.getId(),
                                ProductOrigin.DOMESTIC, "Electronics", "/assets/headphones.svg"),
                        new Product("Bàn phím cơ Compact", new BigDecimal("890000"), techSeller.getId(),
                                ProductOrigin.INTERNATIONAL, "Electronics", "/assets/keyboard.svg"),
                        new Product("Túi da Milano", new BigDecimal("2100000"), globalSeller.getId(),
                                ProductOrigin.INTERNATIONAL, "Fashion", "/assets/bag.svg"),
                        new Product("Máy lọc không khí Mini", new BigDecimal("1750000"), globalSeller.getId(),
                                ProductOrigin.INTERNATIONAL, "Home", "/assets/air-purifier.svg")
                ));
            }
        };
    }
}
