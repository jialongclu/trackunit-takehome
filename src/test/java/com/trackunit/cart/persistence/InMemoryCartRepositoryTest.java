package com.trackunit.cart.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;

class InMemoryCartRepositoryTest {

	private final InMemoryCartRepository repository = new InMemoryCartRepository();

	@Test
	void findsSavedCart() {
		UUID cartId = UUID.randomUUID();
		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", 2))));

		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 2));
	}

	@Test
	void unknownCartIsEmpty() {
		assertThat(repository.findById(UUID.randomUUID())).isEmpty();
	}

}
