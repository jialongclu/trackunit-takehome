package com.trackunit.cart.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * An immutable record of a successful cart change, published only after the cart is saved.
 */
public sealed interface CartEvent permits ItemAdded, ItemRemoved {

	UUID eventId();

	UUID cartId();

	String productId();

	int quantity();

	BigDecimal unitPrice();

	Instant occurredAt();

}
