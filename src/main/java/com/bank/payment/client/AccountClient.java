package com.bank.payment.client;

import java.math.BigDecimal;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(
    name = "account-service")
public interface AccountClient {

    @GetMapping("/api/accounts/{accountNumber}")
    String getAccount(@PathVariable Long accountNumber);
    
    @PutMapping("/api/transfer")
    String transfer(
            @RequestParam("fromAccount") Long fromAccount,
            @RequestParam("toAccount") Long toAccount,
            @RequestParam("amount") BigDecimal amount,
            @RequestParam("transactionReference") String transactionReference
    );
}
