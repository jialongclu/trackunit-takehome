package com.trackunit.cart.persistence;

import java.util.List;
import java.util.UUID;

import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;

/**
 * On-disk shape of a cart, kept separate so the domain class stays free of Jackson concerns.
 */
record StoredCart(UUID id, List<CartItem> items) {

	static StoredCart from(Cart cart) {
		return new StoredCart(cart.id(), cart.items());
	}

	Cart toCart() {
		return new Cart(id, items);
	}

}
