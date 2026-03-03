package com.tradeaxis.payment.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;
import com.tradeaxis.payment.entity.EscrowRecord;
import com.tradeaxis.payment.enums.EscrowStatus;

public interface EscrowRepository extends JpaRepository<EscrowRecord, UUID> {
	
	 Optional<EscrowRecord> findByOrderId(String orderId);

    Optional<EscrowRecord> findByPaymentId(String paymentId);

    List<EscrowRecord> findByStatus(EscrowStatus status);

}
