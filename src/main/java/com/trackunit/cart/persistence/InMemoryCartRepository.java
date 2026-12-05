package com.trackunit.cart.persistence;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import com.trackunit.cart.domain.Cart;

/**
 * Non-durable repository for tests. Stores copies so callers cannot mutate saved state.
 */
public class InMemoryCartRepository implements CartRepository {

	private final Map<UUID, Cart> carts = new ConcurrentHashMap<>();

	@Override
	public Optional<Cart> findById(UUID cartId) {
		return Optional.ofNullable(carts.get(cartId)).map(InMemoryCartRepository::copy);
	}

	@Override
	public void save(Cart cart) {
		carts.put(cart.id(), copy(cart));
	}

	private static Cart copy(Cart cart) {
		return new Cart(cart.id(), cart.items());
	}

}
