package com.trackunit.cart.domain;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

class CartRemoveTest {

	@Test
	void removeLineDropsWholeLineAndReturnsAmountRemoved() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 3), new CartItem("sku-7", 1)));

		int removed = cart.removeLine("sku-42");

		assertThat(removed).isEqualTo(3);
		assertThat(cart.items()).containsExactly(new CartItem("sku-7", 1));
	}

	@Test
	void partialRemoveLowersQuantity() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 3)));

		int removed = cart.remove("sku-42", 2);

		assertThat(removed).isEqualTo(2);
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 1));
	}

	@Test
	void partialRemoveToZeroDropsLine() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		cart.remove("sku-42", 2);

		assertThat(cart.items()).isEmpty();
	}

	@Test
	void removingMoreThanHeldIsRejectedAndCartUnchanged() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		assertThatThrownBy(() -> cart.remove("sku-42", 5)).isInstanceOf(InsufficientQuantityException.class)
			.hasMessage("Cannot remove 5 of sku-42; cart holds 2");
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2));
	}

	@Test
	void removingProductNotInCartIsRejected() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		assertThatThrownBy(() -> cart.removeLine("sku-7")).isInstanceOf(ItemNotInCartException.class);
		assertThatThrownBy(() -> cart.remove("sku-7", 1)).isInstanceOf(ItemNotInCartException.class);
	}

	@Test
	void partialRemoveRejectsNonPositiveQuantity() {
		Cart cart = new Cart(UUID.randomUUID(), List.of(new CartItem("sku-42", 2)));

		assertThatThrownBy(() -> cart.remove("sku-42", 0)).isInstanceOf(IllegalArgumentException.class);
		assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2));
	}

}
