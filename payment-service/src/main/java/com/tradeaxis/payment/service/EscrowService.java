package com.tradeaxis.payment.service;

import java.util.UUID;

import com.tradeaxis.payment.entity.EscrowRecord;
import com.tradeaxis.payment.entity.Payment;

public interface EscrowService {

    void holdFunds(Payment payment);

    void releaseForSettlement(String orderId);

    void settleEscrow(String orderId, String settlementTxnId);

    EscrowRecord getEscrowByOrderId(String orderId);
    void createEscrow(Payment payment);

//	void releaseEscrow(String escrowId);

	void releaseEscrow(UUID escrowId);
}
