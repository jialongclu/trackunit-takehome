package com.trackunit.cart.events;

import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.trackunit.cart.domain.CartEvent;

/**
 * Fans each event out to every registered listener in-process. Shows the fan-out, not durable
 * delivery: an event is lost if the process dies between save and publish (the outbox
 * pattern is the fix).
 */
@Component
public class InMemoryEventPublisher implements EventPublisher {

	private static final Logger log = LoggerFactory.getLogger(InMemoryEventPublisher.class);

	private final List<EventListener> listeners;

	public InMemoryEventPublisher(List<EventListener> listeners) {
		this.listeners = List.copyOf(listeners);
	}

	@Override
	public void publish(CartEvent event) {
		for (EventListener listener : listeners) {
			try {
				listener.onEvent(event);
			}
			catch (RuntimeException ex) {
				log.error("Listener {} failed on event {}", listener.getClass().getSimpleName(), event.eventId(), ex);
			}
		}
	}

}
