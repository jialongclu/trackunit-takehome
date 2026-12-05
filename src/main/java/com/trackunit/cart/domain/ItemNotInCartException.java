package com.trackunit.cart.domain;

public class ItemNotInCartException extends RuntimeException {

	public ItemNotInCartException(String productId) {
		super("Product " + productId + " is not in the cart");
	}

}
