package com.bank.payment.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.bank.payment.entity.Payment;
import com.bank.payment.repository.PaymentRepository;

import io.github.resilience4j.ratelimiter.annotation.RateLimiter;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final AccountServiceClient accountServiceClient;
    
    @RateLimiter(name = "paymentService",
    		fallbackMethod = "rateLimitFallback"
    		)
    public Payment createPayment(Long accountNumber, BigDecimal amount) {
    	accountServiceClient.getAccount(accountNumber);
        Payment payment = new Payment();
        payment.setFromAccount(accountNumber);
        payment.setAmount(amount);
        payment.setStatus("INITIATED");
        return paymentRepository.save(payment);
    }
    public Payment rateLimitFallback(
            Long accountNumber,
            BigDecimal amount,
            Throwable ex) {

        throw new RuntimeException(
            "Too many payment requests. Please try again later."
        );
    }
    
    public Payment initiateTransfer(
            Long fromAccount,
            Long toAccount,
            BigDecimal amount,
            String idempotencyKey) {

        // 1. Validate idempotency key
        if (idempotencyKey == null || idempotencyKey.isBlank()) {
            throw new IllegalArgumentException("Idempotency key is required");
        }

        // 2. Check existing payment
        Optional<Payment> existingPayment =
                paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existingPayment.isPresent()) {
        	  System.out.println("EXISTING PAYMENT FOUND");
            Payment existing = existingPayment.get();

            // Verify same request details
            if (!existing.getFromAccount().equals(fromAccount)
                    || !existing.getToAccount().equals(toAccount)
                    || existing.getAmount().compareTo(amount) != 0) {

                throw new IllegalArgumentException(
                        "Idempotency key already used for another request");
            }
            System.out.println("DUPLICATE REQUEST - RETURNING EXISTING PAYMENT");
            return existing;
        }

        // 3. Create new payment
        Payment payment = new Payment();

        payment.setFromAccount(fromAccount);
        payment.setToAccount(toAccount);
        payment.setAmount(amount);
        payment.setStatus("INITIATED");
        payment.setIdempotencyKey(idempotencyKey);

        String transactionReference = UUID.randomUUID().toString();
        payment.setTransactionReference(transactionReference);

        // Save before calling Account Service
        payment = paymentRepository.save(payment);

        // 4. Call Account Service
        try {
            payment.setLastAttemptAt(LocalDateTime.now());
            payment.setRetryCount(payment.getRetryCount() + 1);
            paymentRepository.save(payment);
            
        accountServiceClient.transfer(
                fromAccount,
                toAccount,
                amount,
                transactionReference
        );

        // 5. Update status
        payment.setStatus("SUCCESS");
        payment.setFailureReason(null);
        } catch (Exception ex) {

            payment.setStatus("INITIATED");
            payment.setFailureReason(
                    "ACCOUNT_SERVICE_ERROR: " + ex.getMessage()
            );

            paymentRepository.save(payment);

            throw ex;
        }

        return paymentRepository.save(payment);
    }
    public Payment recoverPayment(String idempotencyKey) {

        Payment payment = paymentRepository
                .findByIdempotencyKey(idempotencyKey)
                .orElseThrow(() ->
                    new IllegalArgumentException("Payment not found"));

        if ("SUCCESS".equals(payment.getStatus())) {
            return payment;
        }

        if (!"INITIATED".equals(payment.getStatus())) {
            throw new IllegalStateException(
                    "Payment is not eligible for recovery");
        }

        payment.setLastAttemptAt(LocalDateTime.now());
        payment.setRetryCount(payment.getRetryCount() + 1);
        paymentRepository.save(payment);

        accountServiceClient.transfer(
                payment.getFromAccount(),
                payment.getToAccount(),
                payment.getAmount(),
                payment.getTransactionReference()
        );

        payment.setStatus("SUCCESS");
        payment.setFailureReason(null);

        return paymentRepository.save(payment);
    }
}
