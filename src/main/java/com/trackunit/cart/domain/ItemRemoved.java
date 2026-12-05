package com.trackunit.cart.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * {@code quantity} is the amount removed, not the line's new total. {@code unitPrice} is the
 * catalogue price at that moment.
 */
public record ItemRemoved(UUID eventId, UUID cartId, String productId, int quantity, BigDecimal unitPrice,
		Instant occurredAt) implements CartEvent {
}
