package com.pacopix.pacopix_app.entity;

import com.pacopix.pacopix_app.enums.AccountStatus;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
@Getter
@Setter
@NoArgsConstructor
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "account_number", nullable = false, unique = true)
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Column(name = "daily_pix_limit", nullable = false, precision = 19, scale = 2)
    private BigDecimal dailyPixLimit = new BigDecimal("20000.00");

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "transaction_pin_hash", nullable = false, length = 255)
    private String transactionPinHash;

    public Account(String accountNumber, User user, String transactionPinHash) {
        this.accountNumber = accountNumber;
        this.user = user;
        this.transactionPinHash = transactionPinHash;
    }
}
