package com.trackunit.cart.domain;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * A cart holds product IDs and quantities only; prices always come from the catalogue.
 */
public class Cart {

	private final UUID id;

	private final Map<String, CartItem> items = new LinkedHashMap<>();

	public Cart(UUID id) {
		this.id = id;
	}

	public Cart(UUID id, Collection<CartItem> items) {
		this(id);
		items.forEach(item -> this.items.put(item.productId(), item));
	}

	public UUID id() {
		return id;
	}

	public List<CartItem> items() {
		return List.copyOf(items.values());
	}

}
