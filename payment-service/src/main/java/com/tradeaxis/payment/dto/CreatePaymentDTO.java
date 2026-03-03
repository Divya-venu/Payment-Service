package com.tradeaxis.payment.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class CreatePaymentDTO {
	private String orderId;
    private String buyerId;
    private BigDecimal amount;

}
