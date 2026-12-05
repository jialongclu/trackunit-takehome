package com.trackunit.cart.catalog;

import java.math.BigDecimal;
import java.util.Map;
import java.util.Optional;

import org.springframework.stereotype.Component;

/**
 * Hard-coded, read-only catalogue standing in for a real product or pricing service.
 */
@Component
public class InMemoryProductCatalog implements ProductCatalog {

	private static final Map<String, Product> PRODUCTS = Map.of(
			"sku-42", new Product("sku-42", "Tracker", new BigDecimal("19.99")),
			"sku-7", new Product("sku-7", "GPS Antenna", new BigDecimal("4.50")),
			"sku-100", new Product("sku-100", "Fleet Gateway", new BigDecimal("149.00")));

	@Override
	public Optional<Product> findById(String productId) {
		return Optional.ofNullable(PRODUCTS.get(productId));
	}

}
