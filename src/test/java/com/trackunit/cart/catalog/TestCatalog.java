package com.trackunit.cart.catalog;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/**
 * Builds a test-owned {@link ProductCatalog} that knows only the given products, so tests
 * declare the catalogue data they assert on instead of relying on production seed data.
 */
public final class TestCatalog {

	private TestCatalog() {
	}

	public static ProductCatalog of(Product... products) {
		Map<String, Product> byId = new HashMap<>();
		for (Product product : products) {
			byId.put(product.id(), product);
		}
		return id -> Optional.ofNullable(byId.get(id));
	}

}
