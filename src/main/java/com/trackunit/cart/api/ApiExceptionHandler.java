package com.trackunit.cart.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.trackunit.cart.service.ProductNotFoundException;

/**
 * Maps cart errors to RFC 9457 problem responses. Spring's built-in handler covers framework
 * errors such as validation failures and malformed request bodies.
 */
@RestControllerAdvice
public class ApiExceptionHandler {

	@ExceptionHandler(ProductNotFoundException.class)
	ProblemDetail productNotFound(ProductNotFoundException ex) {
		return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
	}

}
