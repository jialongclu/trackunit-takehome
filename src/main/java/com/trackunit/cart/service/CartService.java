package com.trackunit.cart.service;

import java.util.UUID;

import org.springframework.stereotype.Service;

import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.persistence.CartRepository;

@Service
public class CartService {

	private final CartRepository repository;

	private final ProductCatalog catalog;

	public CartService(CartRepository repository, ProductCatalog catalog) {
		this.repository = repository;
		this.catalog = catalog;
	}

	/**
	 * An unknown cart reads as empty; carts are created lazily on the first add.
	 */
	public CartView getCart(UUID cartId) {
		Cart cart = repository.findById(cartId).orElseGet(() -> new Cart(cartId));
		return CartView.of(cart, catalog);
	}

}
