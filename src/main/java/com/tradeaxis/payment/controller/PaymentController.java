package com.tradeaxis.payment.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.razorpay.RazorpayException;
import com.tradeaxis.payment.dto.CreatePaymentDTO;
import com.tradeaxis.payment.dto.PaymentResponseDTO;
import com.tradeaxis.payment.dto.PaymentVerificationDTO;
import com.tradeaxis.payment.dto.RefundRequestDTO;
import com.tradeaxis.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/create")
    public ResponseEntity<PaymentResponseDTO> createPayment(
            @RequestBody CreatePaymentDTO dto) throws RazorpayException {

        return ResponseEntity.ok(paymentService.createPayment(dto));
    }
    
    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(
            @RequestBody PaymentVerificationDTO dto) {

        paymentService.verifyPayment(dto);
        return ResponseEntity.ok("Payment verified successfully");
    }


    @PostMapping("/refund")
    public ResponseEntity<String> refund(@RequestBody RefundRequestDTO dto)
            throws RazorpayException {

        paymentService.refundPayment(dto);
        return ResponseEntity.ok("Refund processed");
    }
}
