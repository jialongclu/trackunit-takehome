package com.trackunit.cart.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;

class CartViewTest {

	private static ProductCatalog catalogOf(Product... products) {
		Map<String, Product> byId = new HashMap<>();
		for (Product product : products) {
			byId.put(product.id(), product);
		}
		return id -> Optional.ofNullable(byId.get(id));
	}

	@Test
	void emptyCartHasNoLinesAndZeroTotal() {
		CartView view = CartView.of(new Cart(UUID.randomUUID()), catalogOf());

		assertThat(view.items()).isEmpty();
		assertThat(view.total()).isEqualByComparingTo("0");
		assertThat(view.total().scale()).isEqualTo(2);
	}

	@Test
	void linesUseCurrentCatalogueNameAndPrice() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));
		ProductCatalog catalog = catalogOf(new Product("sku-42", "Tracker", new BigDecimal("19.99")));

		CartView view = CartView.of(cart, catalog);

		assertThat(view.items()).containsExactly(
				new CartView.Line("sku-42", "Tracker", 2, new BigDecimal("19.99"), new BigDecimal("39.98")));
	}

	@Test
	void totalIsSumOfLineTotals() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2), new CartItem("sku-7", 3)));
		ProductCatalog catalog = catalogOf(new Product("sku-42", "Tracker", new BigDecimal("19.99")),
				new Product("sku-7", "GPS Antenna", new BigDecimal("4.50")));

		CartView view = CartView.of(cart, catalog);

		assertThat(view.total()).isEqualTo(new BigDecimal("53.48"));
	}

	@Test
	void moneyIsRoundedHalfUpToTwoDecimals() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-1", 1)));
		ProductCatalog catalog = catalogOf(new Product("sku-1", "Sticker", new BigDecimal("0.125")));

		CartView view = CartView.of(cart, catalog);

		assertThat(view.items().get(0).lineTotal()).isEqualTo(new BigDecimal("0.13"));
		assertThat(view.total()).isEqualTo(new BigDecimal("0.13"));
	}

}
