package com.tradeaxis.payment.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class PaymentVerificationDTO {
	private String razorpayOrderId;
    private String razorpayPaymentId;
    private String razorpaySignature;

}
