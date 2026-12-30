package com.prerna.ledger;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.*;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "owner_name", nullable = false, length = 100)
    private String ownerName;

    @Column(nullable = false, length = 3)
    private String currency;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "allow_negative", nullable = false)
    private boolean allowNegative = false;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();
    public boolean canPay(BigDecimal amount) {
        return allowNegative || balance.compareTo(amount) >= 0;
    }
    @Column(name = "owner_username", length = 50)
    private String ownerUsername;

    public void assignOwner(String username) {
        this.ownerUsername = username;
    }

    public void addToBalance(BigDecimal amount) {
        balance = balance.add(amount);
    }
    protected Account() {
    }

    public Account(String ownerName, String currency) {
        this.ownerName = ownerName;
        this.currency = currency;
    }

    public Long getId() { return id; }
    public String getOwnerName() { return ownerName; }
    public String getCurrency() { return currency; }
    public BigDecimal getBalance() { return balance; }
}