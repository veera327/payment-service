package com.bank.payment.controller;

import java.math.BigDecimal;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bank.payment.entity.Payment;
import com.bank.payment.service.PaymentService;

import lombok.AllArgsConstructor;

@RestController
@AllArgsConstructor
@RequestMapping("/payments")
public class PaymentController {
	
	//@PostMapping("/payments")
	 private final PaymentService paymentService;

	    @PostMapping
	    public ResponseEntity<Payment> createPayment(
	            @RequestParam Long accountNumber,
	            @RequestParam BigDecimal amount,
	            @RequestHeader("X-Correlation-ID")
	            String correlationId) {
	    	  System.out.println(
	                  "[" + correlationId +
	                  "] PAYMENT REQUEST RECEIVED"
	          );

	        Payment payment = paymentService.createPayment(accountNumber, amount);

	        return ResponseEntity
	                .status(HttpStatus.CREATED)
	                .body(payment);
	    }
	    @PostMapping("/transfer")
	    public ResponseEntity<Payment> transfer(
	            @RequestParam Long fromAccount,
	            @RequestParam Long toAccount,
	            @RequestParam BigDecimal amount,
	            @RequestHeader("X-Correlation-ID") String correlationId,
	            @RequestHeader("Idempotency-Key") String idempotencyKey) {

	        System.out.println(
	                "[" + correlationId + "] PAYMENT REQUEST RECEIVED"
	        );

	        Payment payment = paymentService.initiateTransfer(
	                fromAccount, toAccount, amount, idempotencyKey
	        );

	        return ResponseEntity.status(HttpStatus.CREATED).body(payment);
	        
	        
	    }
	    @PostMapping("/recover/{idempotencyKey}")
	    public ResponseEntity<Payment> recoverPayment(
	            @PathVariable String idempotencyKey) {

	        Payment payment = paymentService.recoverPayment(idempotencyKey);

	        return ResponseEntity.ok(payment);
	    }
}
