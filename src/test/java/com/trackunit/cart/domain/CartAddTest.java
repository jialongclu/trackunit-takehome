package com.trackunit.cart.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class CartAddTest {

	@Test
	void addingNewProductCreatesLine() {
		Cart cart = new Cart(UUID.randomUUID());

		CartItem item = cart.add("sku-42", 2);

		assertThat(item).isEqualTo(new CartItem("sku-42", 2));
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2));
	}

	@Test
	void addingExistingProductMergesIntoOneLine() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		CartItem item = cart.add("sku-42", 3);

		assertThat(item).isEqualTo(new CartItem("sku-42", 5));
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 5));
	}

	@Test
	void containsReportsWhetherProductHasALine() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		assertThat(cart.contains("sku-42")).isTrue();
		assertThat(cart.contains("sku-7")).isFalse();
	}

	@Test
	void addingNonPositiveQuantityIsRejectedAndCartUnchanged() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		assertThatThrownBy(() -> cart.add("sku-42", 0)).isInstanceOf(IllegalArgumentException.class);
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2));
	}

}
