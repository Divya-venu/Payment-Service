package com.tradeaxis.payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.tradeaxis.payment.enums.PaymentMethod;
import com.tradeaxis.payment.enums.PaymentStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "payments")
@Data
public class Payment {

    @Id
    @Column(length = 36)
    private String id;   // UUID STRING

    @Column(length = 50)
    private String buyerId;

    @Column(length = 50)
    private String orderId;

    @Column(length = 100)
    private String razorpayOrderId;

    @Column(length = 100)
    private String razorpayPaymentId;

    @Column(length = 255)
    private String razorpaySignature;

    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    private PaymentStatus status;

    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
}