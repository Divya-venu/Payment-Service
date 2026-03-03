package com.tradeaxis.payment.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;


@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class RefundRequestDTO {
	private String paymentId;
    private BigDecimal amount;

}
