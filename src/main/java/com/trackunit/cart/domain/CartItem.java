package com.trackunit.cart.domain;

public record CartItem(String productId, int quantity) {

	public CartItem {
		if (quantity <= 0) {
			throw new IllegalArgumentException("quantity must be positive, was " + quantity);
		}
	}

}
