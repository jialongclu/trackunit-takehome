package com.trackunit.cart.domain;

import java.util.UUID;

public class Cart {

	private final UUID id;

	public Cart(UUID id) {
		this.id = id;
	}

	public UUID id() {
		return id;
	}

}
