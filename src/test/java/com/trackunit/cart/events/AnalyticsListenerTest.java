package com.trackunit.cart.events;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.domain.ItemAdded;

class AnalyticsListenerTest {

	@Test
	void countsItemsAdded() {
		AnalyticsListener analytics = new AnalyticsListener();

		analytics.onEvent(new ItemAdded(UUID.randomUUID(), UUID.randomUUID(), "sku-42", 2, new BigDecimal("19.99"),
				Instant.now()));
		analytics.onEvent(new ItemAdded(UUID.randomUUID(), UUID.randomUUID(), "sku-7", 3, new BigDecimal("4.50"),
				Instant.now()));

		assertThat(analytics.unitsAdded()).isEqualTo(5);
	}

}
