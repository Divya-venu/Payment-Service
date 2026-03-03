package com.tradeaxis.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.tradeaxis.payment.enums.PaymentStatus;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class PaymentResponseDTO {
	private String paymentId;
    private String razorpayOrderId;
    private BigDecimal amount;
    private PaymentStatus status;
    
    

}
