package com.trackunit.cart.events;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.domain.CartEvent;
import com.trackunit.cart.domain.ItemAdded;

class InMemoryEventPublisherTest {

	private final CartEvent event = new ItemAdded(UUID.randomUUID(), UUID.randomUUID(), "sku-42", 2,
			new BigDecimal("19.99"), Instant.now());

	@Test
	void deliversEventToEveryListener() {
		List<CartEvent> first = new ArrayList<>();
		List<CartEvent> second = new ArrayList<>();
		InMemoryEventPublisher publisher = new InMemoryEventPublisher(List.of(first::add, second::add));

		publisher.publish(event);

		assertThat(first).containsExactly(event);
		assertThat(second).containsExactly(event);
	}

	@Test
	void failingListenerDoesNotStopOthersOrThrow() {
		List<CartEvent> received = new ArrayList<>();
		EventListener failing = e -> {
			throw new IllegalStateException("boom");
		};
		InMemoryEventPublisher publisher = new InMemoryEventPublisher(List.of(failing, received::add));

		assertThatNoException().isThrownBy(() -> publisher.publish(event));
		assertThat(received).containsExactly(event);
	}

}
