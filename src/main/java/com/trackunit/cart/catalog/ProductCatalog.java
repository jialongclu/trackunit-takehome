package com.trackunit.cart.catalog;

import java.util.Optional;

/**
 * Read-only source of truth for product names and prices. Carts never store a price;
 * a real product or pricing service can replace the in-memory implementation.
 */
public interface ProductCatalog {

	Optional<Product> findById(String productId);

}
