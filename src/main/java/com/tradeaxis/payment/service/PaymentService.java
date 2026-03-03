package com.tradeaxis.payment.service;

import com.razorpay.RazorpayException;
import com.tradeaxis.payment.dto.CreatePaymentDTO;
import com.tradeaxis.payment.dto.PaymentResponseDTO;
import com.tradeaxis.payment.dto.PaymentVerificationDTO;
import com.tradeaxis.payment.dto.RefundRequestDTO;

public interface PaymentService {

    PaymentResponseDTO createPayment(CreatePaymentDTO dto) throws RazorpayException;
    
    void verifyPayment(PaymentVerificationDTO dto);


    void handleWebhook(String payload, String signature);

    void refundPayment(RefundRequestDTO dto) throws RazorpayException;
    
    
}
