package com.The.Phenomenals.TrustGate.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@AllArgsConstructor
@Data
@Entity
@NoArgsConstructor
public class Transaction{
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;
    @ManyToOne
    @JoinColumn(name="vendor_id")
    private Vendor vendor;
    @ManyToOne
    @JoinColumn(name="buyer_id")
    private Buyer buyer;
    private BigDecimal amount;
    private String productDescription;

    @Enumerated(EnumType.STRING)
    private PaymentAction action;
    @Enumerated(EnumType.STRING)
    private TransactionStatus status;

    private String confirmationToken;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
