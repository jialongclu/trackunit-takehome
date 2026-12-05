package com.trackunit.cart.service;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;
import com.trackunit.cart.domain.ItemAdded;
import com.trackunit.cart.events.EventPublisher;
import com.trackunit.cart.persistence.CartRepository;

@Service
public class CartService {

	private final CartRepository repository;

	private final ProductCatalog catalog;

	private final EventPublisher publisher;

	public CartService(CartRepository repository, ProductCatalog catalog, EventPublisher publisher) {
		this.repository = repository;
		this.catalog = catalog;
		this.publisher = publisher;
	}

	/**
	 * An unknown cart reads as empty; carts are created lazily on the first add.
	 */
	public CartView getCart(UUID cartId) {
		Cart cart = repository.findById(cartId).orElseGet(() -> new Cart(cartId));
		return CartView.of(cart, catalog);
	}

	/**
	 * Adds to the cart (creating it on first use), saves, and only then publishes {@link ItemAdded}.
	 */
	public AddItemResult addItem(UUID cartId, String productId, int quantity) {
		Product product = catalog.findById(productId).orElseThrow(() -> new ProductNotFoundException(productId));
		Cart cart = repository.findById(cartId).orElseGet(() -> new Cart(cartId));
		boolean created = !cart.contains(productId);
		CartItem item = cart.add(productId, quantity);
		repository.save(cart);
		publisher.publish(new ItemAdded(UUID.randomUUID(), cartId, productId, quantity, product.unitPrice(),
				Instant.now()));
		return new AddItemResult(CartView.Line.of(item, product), created);
	}

}
