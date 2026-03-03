package com.tradeaxis.payment.entity;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.tradeaxis.payment.enums.RefundStatus;

import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;

@Entity
@Table(name = "refunds")
@Getter @Setter
public class Refunds {

    @Id
    private String id;

    private String paymentId;
    private String orderId;

    private BigDecimal refundAmount;

    @Enumerated(EnumType.STRING)
    private RefundStatus status;

    private String razorpayRefundId;

    private LocalDateTime initiatedAt;
    private LocalDateTime completedAt;
}

