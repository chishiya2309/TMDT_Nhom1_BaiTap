package com.nhom1.miniecommerce.domain;

import java.math.BigDecimal;
import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

@Document("users")
public class AppUser {
    @Id
    private String id;

    @Indexed(unique = true)
    private String username;

    private String passwordHash;
    private String name;
    private int accountAgeDays;
    private BigDecimal bnplLimit;
    private boolean hasShippingSubscription;
    private Role role;

    public AppUser() {
    }

    public AppUser(String username, String passwordHash, String name, int accountAgeDays,
                   BigDecimal bnplLimit, boolean hasShippingSubscription, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.name = name;
        this.accountAgeDays = accountAgeDays;
        this.bnplLimit = bnplLimit;
        this.hasShippingSubscription = hasShippingSubscription;
        this.role = role;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAccountAgeDays() {
        return accountAgeDays;
    }

    public void setAccountAgeDays(int accountAgeDays) {
        this.accountAgeDays = accountAgeDays;
    }

    public BigDecimal getBnplLimit() {
        return bnplLimit;
    }

    public void setBnplLimit(BigDecimal bnplLimit) {
        this.bnplLimit = bnplLimit;
    }

    public boolean isHasShippingSubscription() {
        return hasShippingSubscription;
    }

    public void setHasShippingSubscription(boolean hasShippingSubscription) {
        this.hasShippingSubscription = hasShippingSubscription;
    }

    public Role getRole() {
        return role;
    }

    public void setRole(Role role) {
        this.role = role;
    }
}
