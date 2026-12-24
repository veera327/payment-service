package com.bank.payment.Exception;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {
	
	  @ExceptionHandler(AccountServiceUnavailableException.class)
	    public ResponseEntity<String> handleAccountServiceUnavailable(
	            AccountServiceUnavailableException ex) {

	        return ResponseEntity
	                .status(HttpStatus.SERVICE_UNAVAILABLE)
	                .body(ex.getMessage());
	    }
	  
	 
	      @ExceptionHandler(IllegalArgumentException.class)
	      public ResponseEntity<Map<String, String>> handleException(
	              IllegalArgumentException ex) {

	          return ResponseEntity
	                  .badRequest()
	                  .body(Map.of("message", ex.getMessage()));
	      
	  }
	}
