package com.tradeaxis.payment.controller;

import java.util.UUID;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.tradeaxis.payment.entity.EscrowRecord;
import com.tradeaxis.payment.service.EscrowService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/escrow")
@RequiredArgsConstructor
public class EscrowController {

    private final EscrowService escrowService;

    @GetMapping("/{orderId}")
    public EscrowRecord getEscrow(@PathVariable String orderId) {
        return escrowService.getEscrowByOrderId(orderId);
    }

    @PostMapping("/{escrowId}/release")
    public ResponseEntity<String> releaseEscrow(
            @PathVariable UUID escrowId) {

        escrowService.releaseEscrow(escrowId);
        return ResponseEntity.ok("Escrow released successfully");
    }

    @PostMapping("/{orderId}/settle")
    public ResponseEntity<String> settleEscrow(
            @PathVariable String orderId,
            @RequestParam String settlementTxnId) {

        escrowService.settleEscrow(orderId, settlementTxnId);
        return ResponseEntity.ok("Escrow settled successfully");
    }
}
