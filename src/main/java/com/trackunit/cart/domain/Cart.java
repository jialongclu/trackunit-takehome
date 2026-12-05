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

	public boolean contains(String productId) {
		return items.containsKey(productId);
	}

	/**
	 * Adds to the existing line for this product, or creates one. Returns the resulting line.
	 */
	public CartItem add(String productId, int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("quantity must be positive, was " + quantity);
		}
		CartItem existing = items.get(productId);
		int newQuantity = existing == null ? quantity : Math.addExact(existing.quantity(), quantity);
		CartItem item = new CartItem(productId, newQuantity);
		items.put(productId, item);
		return item;
	}

	/**
	 * Removes the whole line for this product. Returns the amount removed.
	 */
	public int removeLine(String productId) {
		CartItem removed = items.remove(productId);
		if (removed == null) {
			throw new ItemNotInCartException(productId);
		}
		return removed.quantity();
	}

	/**
	 * Lowers the line's quantity, dropping the line at zero. Removing more than the cart holds is
	 * rejected and leaves the cart unchanged. Returns the amount removed.
	 */
	public int remove(String productId, int quantity) {
		if (quantity <= 0) {
			throw new IllegalArgumentException("quantity must be positive, was " + quantity);
		}
		CartItem existing = items.get(productId);
		if (existing == null) {
			throw new ItemNotInCartException(productId);
		}
		if (quantity > existing.quantity()) {
			throw new InsufficientQuantityException(productId, quantity, existing.quantity());
		}
		if (quantity == existing.quantity()) {
			items.remove(productId);
		}
		else {
			items.put(productId, new CartItem(productId, existing.quantity() - quantity));
		}
		return quantity;
	}

}
