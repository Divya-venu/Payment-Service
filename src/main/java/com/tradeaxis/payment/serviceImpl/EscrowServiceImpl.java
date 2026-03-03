package com.tradeaxis.payment.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.tradeaxis.payment.entity.EscrowRecord;
import com.tradeaxis.payment.entity.Payment;
import com.tradeaxis.payment.enums.EscrowStatus;
import com.tradeaxis.payment.repository.EscrowRepository;
import com.tradeaxis.payment.service.EscrowService;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class EscrowServiceImpl implements EscrowService {

    private final EscrowRepository escrowRepo;

    @Override
    public void holdFunds(Payment payment) {

        BigDecimal platformFee = payment.getAmount()
                .multiply(BigDecimal.valueOf(0.05));

        BigDecimal sellerAmount = payment.getAmount().subtract(platformFee);

        EscrowRecord escrow = new EscrowRecord();
        escrow.setOrderId(payment.getOrderId());
        escrow.setPaymentId(payment.getId().toString());
        escrow.setSellerId(fetchSellerId(payment.getOrderId()));
        escrow.setAmount(payment.getAmount());
        escrow.setPlatformFee(platformFee);
        escrow.setSellerAmount(sellerAmount);
        escrow.setStatus(EscrowStatus.HELD);
        escrow.setHeldAt(LocalDateTime.now());
        escrow.setNotes("Funds held after successful payment");

        escrowRepo.save(escrow);
    }

//    @Override
//    @Transactional
//    public void releaseForSettlement(String orderId) {
//        EscrowRecord escrow = escrowRepo.findByOrderId(orderId)
//                .orElseThrow(() -> new RuntimeException("Escrow not found"));
//
//        escrow.setStatus(EscrowStatus.READY_FOR_SETTLEMENT);
//        escrow.setReleasedAt(LocalDateTime.now());
//
//        escrowRepo.save(escrow);
//    }

    
    //by sunil
    @Override
    @Transactional
    public void releaseEscrow(UUID escrowId) {

        EscrowRecord escrow = escrowRepo.findById(escrowId)
                .orElseThrow(() -> new RuntimeException("Escrow not found"));

        if (escrow.getStatus() != EscrowStatus.HELD) {
            throw new IllegalStateException("Escrow not in HELD state");
        }

        escrow.setStatus(EscrowStatus.READY_FOR_SETTLEMENT);
        escrow.setReleasedAt(LocalDateTime.now());
    }

    
    @Override
    public void settleEscrow(String orderId, String settlementTxnId) {
        EscrowRecord escrow = escrowRepo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Escrow not found"));

        escrow.setStatus(EscrowStatus.SETTLED);
        escrow.setSettlementTransactionId(settlementTxnId);
        escrow.setSettledAt(LocalDateTime.now());

        escrowRepo.save(escrow);
    }

    @Override
    public EscrowRecord getEscrowByOrderId(String orderId) {
        return escrowRepo.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Escrow not found"));
    }

    private String fetchSellerId(String orderId) {
        // Later: call Order Service
        return "SELLER_1001";
    }
    
    @Override
    public void createEscrow(Payment payment) {

        EscrowRecord escrow = new EscrowRecord();

//        escrow.setId(UUID.randomUUID().toString());
        escrow.setOrderId(payment.getOrderId());
        escrow.setPaymentId(payment.getId());

        // sellerId usually comes from Order Service
        escrow.setSellerId("SELLER_1001");

        escrow.setAmount(payment.getAmount());

        BigDecimal platformFee = payment.getAmount()
                .multiply(new BigDecimal("0.05"));

        escrow.setPlatformFee(platformFee);
        escrow.setSellerAmount(payment.getAmount().subtract(platformFee));

        escrow.setStatus(EscrowStatus.HELD);
        escrow.setHeldAt(LocalDateTime.now());

        escrowRepo.save(escrow);
    }

	@Override
	public void releaseForSettlement(String orderId) {
		// TODO Auto-generated method stub
		
	}

}
