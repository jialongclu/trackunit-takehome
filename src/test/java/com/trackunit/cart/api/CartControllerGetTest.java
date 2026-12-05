package com.trackunit.cart.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;
import com.trackunit.cart.persistence.CartRepository;

@WebMvcTest(CartController.class)
@Import(CartApiTestConfig.class)
class CartControllerGetTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	CartRepository repository;

	@Test
	void unknownCartReturnsEmptyListAndZeroTotal() throws Exception {
		mockMvc.perform(get("/carts/{cartId}/items", UUID.randomUUID()))
			.andExpect(status().isOk())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
			.andExpect(jsonPath("$.items").isEmpty())
			.andExpect(jsonPath("$.total").value(0.0));
	}

	@Test
	void returnsItemsPricedFromCatalogueWithTotal() throws Exception {
		UUID cartId = UUID.randomUUID();
		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", 2))));

		mockMvc.perform(get("/carts/{cartId}/items", cartId))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].productId").value("sku-42"))
			.andExpect(jsonPath("$.items[0].name").value("Tracker"))
			.andExpect(jsonPath("$.items[0].quantity").value(2))
			.andExpect(jsonPath("$.items[0].unitPrice").value(19.99))
			.andExpect(jsonPath("$.items[0].lineTotal").value(39.98))
			.andExpect(jsonPath("$.total").value(39.98));
	}

	@Test
	void nonUuidCartIdReturnsBadRequestProblem() throws Exception {
		mockMvc.perform(get("/carts/{cartId}/items", "not-a-uuid"))
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.status").value(400));
	}

}
