package com.trackunit.cart.persistence;

import java.util.Optional;
import java.util.UUID;

import com.trackunit.cart.domain.Cart;

public interface CartRepository {

	Optional<Cart> findById(UUID cartId);

	void save(Cart cart);

}
