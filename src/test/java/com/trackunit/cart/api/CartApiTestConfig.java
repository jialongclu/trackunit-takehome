package com.trackunit.cart.api;

import java.math.BigDecimal;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.catalog.TestCatalog;
import com.trackunit.cart.events.RecordingEventPublisher;
import com.trackunit.cart.persistence.CartRepository;
import com.trackunit.cart.persistence.InMemoryCartRepository;
import com.trackunit.cart.service.CartService;

/**
 * Wires the real service behind the controller, with a test-owned catalogue, in-memory storage
 * and a recording event publisher.
 */
@TestConfiguration
@Import(CartService.class)
class CartApiTestConfig {

	/** The only product the API tests' catalogue knows about. */
	static final Product TRACKER = new Product("sku-42", "Tracker", new BigDecimal("19.99"));

	@Bean
	ProductCatalog productCatalog() {
		return TestCatalog.of(TRACKER);
	}

	@Bean
	CartRepository cartRepository() {
		return new InMemoryCartRepository();
	}

	@Bean
	RecordingEventPublisher eventPublisher() {
		return new RecordingEventPublisher();
	}

}
