package com.trackunit.cart.events;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArrayList;

import com.trackunit.cart.domain.CartEvent;

/**
 * Test fake that remembers every published event.
 */
public class RecordingEventPublisher implements EventPublisher {

	private final List<CartEvent> events = new CopyOnWriteArrayList<>();

	@Override
	public void publish(CartEvent event) {
		events.add(event);
	}

	public List<CartEvent> events() {
		return List.copyOf(events);
	}

	public List<CartEvent> eventsFor(UUID cartId) {
		return events.stream().filter(event -> event.cartId().equals(cartId)).toList();
	}

}
