package com.nhom1.miniecommerce.service;

import com.nhom1.miniecommerce.domain.AppUser;
import com.nhom1.miniecommerce.domain.Role;
import com.nhom1.miniecommerce.dto.AuthResponse;
import com.nhom1.miniecommerce.dto.LoginRequest;
import com.nhom1.miniecommerce.dto.RegisterRequest;
import com.nhom1.miniecommerce.dto.UserResponse;
import com.nhom1.miniecommerce.exception.ApiException;
import com.nhom1.miniecommerce.repository.UserRepository;
import com.nhom1.miniecommerce.security.JwtService;
import java.math.BigDecimal;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private static final BigDecimal DEFAULT_BNPL_LIMIT = new BigDecimal("10000000");

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtService jwtService;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder,
                       AuthenticationManager authenticationManager, JwtService jwtService) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtService = jwtService;
    }

    public AuthResponse register(RegisterRequest request) {
        if (userRepository.existsByUsername(request.username())) {
            throw new ApiException(HttpStatus.CONFLICT, "Username already exists");
        }

        AppUser user = new AppUser(
                request.username(),
                passwordEncoder.encode(request.password()),
                request.name(),
                0,
                DEFAULT_BNPL_LIMIT,
                request.hasShippingSubscription(),
                Role.BUYER
        );
        AppUser saved = userRepository.save(user);
        return response(saved);
    }

    public AuthResponse login(LoginRequest request) {
        authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                request.username(),
                request.password()
        ));

        AppUser user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new ApiException(HttpStatus.UNAUTHORIZED, "Invalid credentials"));
        return response(user);
    }

    private AuthResponse response(AppUser user) {
        return new AuthResponse(jwtService.generateToken(user.getUsername(), user.getRole()), UserResponse.from(user));
    }
}
