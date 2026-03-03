package com.tradeaxis.payment.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import com.tradeaxis.payment.enums.EscrowStatus;

public class EscrowDTO {
	
	private String orderId;
    private String paymentId;
    private String sellerId;

    private BigDecimal amount;
    private BigDecimal platformFee;
    private BigDecimal sellerAmount;

    private EscrowStatus status;

    private LocalDateTime heldAt;

}
