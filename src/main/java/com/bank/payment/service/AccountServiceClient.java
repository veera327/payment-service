package com.bank.payment.service;

import java.math.BigDecimal;

import org.springframework.stereotype.Service;

import com.bank.payment.Exception.AccountServiceUnavailableException;
import com.bank.payment.client.AccountClient;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AccountServiceClient {

    private final AccountClient accountClient;
    @Retry(name = "accountService")
    @CircuitBreaker(
    	    name = "accountService",
    	    fallbackMethod = "accountServiceFallback"
    	)
    	public String getAccount(Long accountNumber) {
    	System.out.println(">>> FEIGN CALL STARTED");
    	    return accountClient.getAccount(accountNumber);
    	}

    	public String accountServiceFallback(
    	        Long accountNumber, Throwable ex) {
    		 System.out.println(">>> CIRCUIT BREAKER FALLBACK");
    	    throw new AccountServiceUnavailableException(
    	        "Account Service is currently unavailable"
    	    );
    	}
    	
    	@Retry(name = "accountService")
    	@CircuitBreaker(
    	    name = "accountService",
    	    fallbackMethod = "transferFallback"
    	)
    	
    	
    	public String transfer(
    	        Long fromAccount,
    	        Long toAccount,
    	        BigDecimal amount,
    	        String transactionReference) {

    	    return accountClient.transfer(
    	            fromAccount,
    	            toAccount,
    	            amount,
    	            transactionReference
    	    );
    	}
    	
    	public String transferFallback(
    	        Long fromAccount,
    	        Long toAccount,
    	        BigDecimal amount,
    	        String transactionReference,
    	        Throwable ex) {

    	    ex.printStackTrace();

    	    throw new AccountServiceUnavailableException(
    	        "Account Service failed: " + ex.getMessage()
    	    );
    	}
}