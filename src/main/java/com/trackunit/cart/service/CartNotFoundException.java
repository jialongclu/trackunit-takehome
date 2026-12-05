package com.trackunit.cart.service;

import java.util.UUID;

public class CartNotFoundException extends RuntimeException {

	public CartNotFoundException(UUID cartId) {
		super("Cart " + cartId + " does not exist");
	}

}
