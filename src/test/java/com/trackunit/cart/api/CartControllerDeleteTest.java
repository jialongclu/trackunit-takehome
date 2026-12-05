package com.trackunit.cart.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;
import com.trackunit.cart.events.RecordingEventPublisher;
import com.trackunit.cart.persistence.CartRepository;

@WebMvcTest(CartController.class)
@Import(CartApiTestConfig.class)
class CartControllerDeleteTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	CartRepository repository;

	@Autowired
	RecordingEventPublisher publisher;

	private UUID cartHoldingTwoTrackers() {
		UUID cartId = UUID.randomUUID();
		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", 2))));
		return cartId;
	}

	@Test
	void removesWholeLineAndReturnsNoContent() throws Exception {
		UUID cartId = cartHoldingTwoTrackers();

		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", cartId, "sku-42"))
			.andExpect(status().isNoContent())
			.andExpect(content().string(""));

		mockMvc.perform(get("/carts/{cartId}/items", cartId))
			.andExpect(jsonPath("$.items").isEmpty())
			.andExpect(jsonPath("$.total").value(0.0));
		assertThat(publisher.eventsFor(cartId)).hasSize(1);
	}

	@Test
	void partialRemoveLowersQuantity() throws Exception {
		UUID cartId = cartHoldingTwoTrackers();

		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", cartId, "sku-42").param("quantity", "1"))
			.andExpect(status().isNoContent());

		mockMvc.perform(get("/carts/{cartId}/items", cartId))
			.andExpect(jsonPath("$.items[0].quantity").value(1))
			.andExpect(jsonPath("$.total").value(19.99));
	}

	@Test
	void removingMoreThanHeldReturnsBadRequestAndLeavesCartUnchanged() throws Exception {
		UUID cartId = cartHoldingTwoTrackers();

		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", cartId, "sku-42").param("quantity", "5"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Cannot remove 5 of sku-42; cart holds 2"));

		mockMvc.perform(get("/carts/{cartId}/items", cartId)).andExpect(jsonPath("$.items[0].quantity").value(2));
		assertThat(publisher.eventsFor(cartId)).isEmpty();
	}

	@ParameterizedTest
	@ValueSource(strings = { "0", "-1", "1.5", "two" })
	void invalidQuantityReturnsBadRequestProblem(String quantity) throws Exception {
		UUID cartId = cartHoldingTwoTrackers();

		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", cartId, "sku-42").param("quantity", quantity))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		assertThat(publisher.eventsFor(cartId)).isEmpty();
	}

	@Test
	void unknownCartReturnsNotFoundProblem() throws Exception {
		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", UUID.randomUUID(), "sku-42"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

	@Test
	void productNotInCartReturnsNotFoundProblem() throws Exception {
		UUID cartId = cartHoldingTwoTrackers();

		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", cartId, "sku-7"))
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		assertThat(publisher.eventsFor(cartId)).isEmpty();
	}

	@Test
	void nonUuidCartIdReturnsBadRequestProblem() throws Exception {
		mockMvc.perform(delete("/carts/{cartId}/items/{productId}", "not-a-uuid", "sku-42"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

}
