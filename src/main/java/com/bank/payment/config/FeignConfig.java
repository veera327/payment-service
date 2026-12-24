package com.bank.payment.config;

import feign.RequestInterceptor;
import feign.RequestTemplate;

import jakarta.servlet.http.HttpServletRequest;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Configuration
public class FeignConfig {

	@Bean
	public RequestInterceptor correlationIdInterceptor() {
	    return template -> {

	        ServletRequestAttributes attributes =
	                (ServletRequestAttributes)
	                RequestContextHolder.getRequestAttributes();

	        if (attributes != null) {
	            HttpServletRequest request =
	                    attributes.getRequest();

	            String correlationId =
	                    request.getHeader("X-Correlation-ID");

	            if (correlationId != null) {
	                template.header("X-Correlation-ID", correlationId);
	            }
	            
	            String idempotencyKey =
	                    request.getHeader("Idempotency-Key");

	            if (idempotencyKey != null) {
	                template.header("Idempotency-Key", idempotencyKey);
	            }

	            String authorization =
	                    request.getHeader("Authorization");

	            if (authorization != null) {
	                template.header("Authorization", authorization);
	            }
	        }
	    };
	}
}