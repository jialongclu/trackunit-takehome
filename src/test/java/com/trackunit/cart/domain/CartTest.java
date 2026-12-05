package com.trackunit.cart.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class CartTest {

	@Test
	void newCartHasNoItems() {
		Cart cart = new Cart(UUID.randomUUID());

		assertThat(cart.items()).isEmpty();
	}

	@Test
	void restoredCartKeepsItemsInOrder() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2), new CartItem("sku-7", 1)));

		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2), new CartItem("sku-7", 1));
	}

	@Test
	void cartItemRejectsNonPositiveQuantity() {
		assertThatThrownBy(() -> new CartItem("sku-42", 0)).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> new CartItem("sku-42", -1)).isInstanceOf(IllegalArgumentException.class);
	}

}
