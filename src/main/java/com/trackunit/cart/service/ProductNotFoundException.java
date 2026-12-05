package com.trackunit.cart.service;

public class ProductNotFoundException extends RuntimeException {

	public ProductNotFoundException(String productId) {
		super("Product " + productId + " is not in the catalogue");
	}

}
