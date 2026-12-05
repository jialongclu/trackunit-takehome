package com.trackunit.cart.catalog;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

class InMemoryProductCatalogTest {

	private final InMemoryProductCatalog catalog = new InMemoryProductCatalog();

	@Test
	void findsKnownProductWithNameAndPrice() {
		assertThat(catalog.findById("sku-42"))
			.contains(new Product("sku-42", "Tracker", new BigDecimal("19.99")));
	}

	@Test
	void unknownProductIsEmpty() {
		assertThat(catalog.findById("sku-does-not-exist")).isEmpty();
	}

}
