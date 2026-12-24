package com.bank.payment.Exception;

public class AccountServiceUnavailableException extends RuntimeException {
	 public AccountServiceUnavailableException(String message) {
	        super(message);
	    }
}
