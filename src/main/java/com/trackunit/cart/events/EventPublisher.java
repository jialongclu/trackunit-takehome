package com.trackunit.cart.events;

import com.trackunit.cart.domain.CartEvent;

/**
 * The seam where a real broker (Kafka) or an outbox relay plugs in.
 */
public interface EventPublisher {

	void publish(CartEvent event);

}
