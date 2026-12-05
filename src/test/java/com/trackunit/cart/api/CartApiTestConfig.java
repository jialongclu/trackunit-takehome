package com.trackunit.cart.api;

import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;

import com.trackunit.cart.catalog.InMemoryProductCatalog;
import com.trackunit.cart.persistence.CartRepository;
import com.trackunit.cart.persistence.InMemoryCartRepository;
import com.trackunit.cart.service.CartService;

/**
 * Wires the real service and catalogue behind the controller, with in-memory storage.
 */
@TestConfiguration
@Import({ CartService.class, InMemoryProductCatalog.class })
class CartApiTestConfig {

	@Bean
	CartRepository cartRepository() {
		return new InMemoryCartRepository();
	}

}
