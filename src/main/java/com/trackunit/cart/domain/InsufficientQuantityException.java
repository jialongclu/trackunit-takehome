package com.trackunit.cart.domain;

public class InsufficientQuantityException extends RuntimeException {

	public InsufficientQuantityException(String productId, int requested, int held) {
		super("Cannot remove " + requested + " of " + productId + "; cart holds " + held);
	}

}
