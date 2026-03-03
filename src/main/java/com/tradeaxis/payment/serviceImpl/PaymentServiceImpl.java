package com.tradeaxis.payment.serviceImpl;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Refund;
import com.razorpay.Utils;
import com.tradeaxis.payment.dto.CreatePaymentDTO;
import com.tradeaxis.payment.dto.PaymentResponseDTO;
import com.tradeaxis.payment.dto.PaymentVerificationDTO;
import com.tradeaxis.payment.dto.RefundRequestDTO;
import com.tradeaxis.payment.entity.Payment;
import com.tradeaxis.payment.entity.Refunds;
import com.tradeaxis.payment.enums.PaymentStatus;
import com.tradeaxis.payment.enums.RefundStatus;
import com.tradeaxis.payment.repository.PaymentRepository;
import com.tradeaxis.payment.repository.RefundRepository;
import com.tradeaxis.payment.service.EscrowService;
import com.tradeaxis.payment.service.PaymentService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class PaymentServiceImpl implements PaymentService {

    private final PaymentRepository paymentRepo;
    private final RefundRepository refundRepo;
    private final RazorpayClient razorpayClient;
     private final EscrowService escrowService;
    
    private static final String ORDER_PREFIX = "TRADEAXIS_ORDER_";


    
    
    @Value("${razorpay.key.secret}")
    private String razorpayKeySecret;

    @Value("${razorpay.webhook.secret}")
    private String webhookSecret;
    
    
    private BigDecimal fetchOrderAmount(String orderId) {
        // Later call Order Service
        return BigDecimal.valueOf(1001);
    }

    private String fetchBuyerId() {
        // Later extract from JWT / Auth service
        return "BUYER_9001";
    }
    
    //sunil
    private String generateOrderId() {
        return ORDER_PREFIX + System.currentTimeMillis();
    }



    // =========================================================
    // CREATE PAYMENT (RAZORPAY ORDER CREATION)
    // =========================================================
    @Override
    public PaymentResponseDTO createPayment(CreatePaymentDTO dto) throws RazorpayException {
    	
    	

        // 1️⃣ Fetch order details from Order Service (mocked for now)
        BigDecimal amount = fetchOrderAmount(dto.getOrderId());
        String buyerId = fetchBuyerId();
        
        String orderId = generateOrderId();//by sunil

        JSONObject request = new JSONObject();
        request.put("amount", amount.multiply(BigDecimal.valueOf(100)).intValue());
        request.put("currency", "INR");
//        request.put("receipt", dto.getOrderId());
        request.put("receipt", orderId);


        Order order = razorpayClient.orders.create(request);

        Payment payment = new Payment();
        payment.setId(UUID.randomUUID().toString());
//        payment.setOrderId(dto.getOrderId());
        payment.setOrderId(orderId);
        payment.setBuyerId(buyerId);
        payment.setAmount(amount);
        payment.setRazorpayOrderId(order.get("id"));
        payment.setStatus(PaymentStatus.PENDING);
        payment.setInitiatedAt(LocalDateTime.now());
        
        System.out.println("order_id"+ dto.getOrderId());

        paymentRepo.save(payment);

        return new PaymentResponseDTO(
                payment.getId(),
                payment.getRazorpayOrderId(),
                payment.getAmount(),
                payment.getStatus()
        );
    }

    // =========================================================
    // VERIFY PAYMENT (SIGNATURE VERIFICATION)
    // =========================================================
    @Override
    public void verifyPayment(PaymentVerificationDTO dto) {

        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", dto.getRazorpayOrderId());
            options.put("razorpay_payment_id", dto.getRazorpayPaymentId());
            options.put("razorpay_signature", dto.getRazorpaySignature());

            boolean isValid = Utils.verifyPaymentSignature(options, razorpayKeySecret);

            if (!isValid) {
                throw new RuntimeException("Invalid payment signature");
            }

            Payment payment = paymentRepo
                    .findByRazorpayOrderId(dto.getRazorpayOrderId())
                    .orElseThrow(() -> new RuntimeException("Payment not found"));

            // Idempotency check
            if (payment.getStatus() == PaymentStatus.SUCCESS) {
                return;
            }

            payment.setRazorpayPaymentId(dto.getRazorpayPaymentId());
            payment.setRazorpaySignature(dto.getRazorpaySignature());
            payment.setStatus(PaymentStatus.SUCCESS);
            payment.setCompletedAt(LocalDateTime.now());

            paymentRepo.save(payment);
            
            // 5️⃣ CREATE ESCROW 🔥 (RIGHT HERE)
            escrowService.createEscrow(payment);

        } catch (Exception e) {
            throw new RuntimeException("Payment verification failed", e);
        }
    }

    // =========================================================
    // WEBHOOK HANDLING (PAYMENT CAPTURED)
    // =========================================================
    @Override
    public void handleWebhook(String payload, String signature) {

        try {
            Utils.verifyWebhookSignature(payload, signature, webhookSecret);

            JSONObject json = new JSONObject(payload);
            String event = json.getString("event");

            if (!"payment.captured".equals(event)) {
                return;
            }

            JSONObject entity = json.getJSONObject("payload")
                    .getJSONObject("payment")
                    .getJSONObject("entity");

            if (!"captured".equals(entity.getString("status"))) {
                return;
            }

            String razorpayOrderId = entity.getString("order_id");

            Payment payment = paymentRepo
                    .findByRazorpayOrderId(razorpayOrderId)
                    .orElseThrow();

            if (payment.getStatus() != PaymentStatus.SUCCESS) {
                payment.setStatus(PaymentStatus.SUCCESS);
                payment.setRazorpayPaymentId(entity.getString("id"));
                payment.setCompletedAt(LocalDateTime.now());
                paymentRepo.save(payment);
            }

        } catch (Exception e) {
            throw new RuntimeException("Webhook processing failed", e);
        }
    }

    // =========================================================
    // REFUND PAYMENT
    // =========================================================
    @Override
    public void refundPayment(RefundRequestDTO dto) throws RazorpayException {

        Payment payment = paymentRepo.findById(dto.getPaymentId())
                .orElseThrow(() -> new RuntimeException("Payment not found"));

        if (payment.getStatus() != PaymentStatus.SUCCESS) {
            throw new RuntimeException("Only successful payments can be refunded");
        }

        JSONObject request = new JSONObject();
        request.put("amount",
                dto.getAmount().multiply(BigDecimal.valueOf(100)).intValue());

        Refund refund = razorpayClient.payments
                .refund(payment.getRazorpayPaymentId(), request);

        Refunds refundEntity = new Refunds();
        refundEntity.setId(java.util.UUID.randomUUID().toString());
        refundEntity.setPaymentId(payment.getId());
        refundEntity.setOrderId(payment.getOrderId());
        refundEntity.setRefundAmount(dto.getAmount());
        refundEntity.setStatus(RefundStatus.COMPLETED);
        refundEntity.setRazorpayRefundId(refund.get("id"));
        refundEntity.setInitiatedAt(LocalDateTime.now());

        refundRepo.save(refundEntity);

        payment.setStatus(PaymentStatus.REFUNDED);
        paymentRepo.save(payment);
    }
}
