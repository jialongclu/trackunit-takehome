package com.trackunit.cart.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.trackunit.cart.events.RecordingEventPublisher;

@WebMvcTest(CartController.class)
@Import(CartApiTestConfig.class)
class CartControllerPostTest {

	@Autowired
	MockMvc mockMvc;

	@Autowired
	RecordingEventPublisher publisher;

	private ResultActions postItem(Object cartId, String body) throws Exception {
		return mockMvc.perform(post("/carts/{cartId}/items", cartId).contentType(MediaType.APPLICATION_JSON).content(body));
	}

	@Test
	void newLineReturnsCreatedWithLineItem() throws Exception {
		UUID cartId = UUID.randomUUID();

		postItem(cartId, """
				{ "productId": "sku-42", "quantity": 2 }
				""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.productId").value("sku-42"))
			.andExpect(jsonPath("$.name").value("Tracker"))
			.andExpect(jsonPath("$.quantity").value(2))
			.andExpect(jsonPath("$.unitPrice").value(19.99))
			.andExpect(jsonPath("$.lineTotal").value(39.98));

		assertThat(publisher.eventsFor(cartId)).hasSize(1);
	}

	@Test
	void mergingIntoExistingLineReturnsOkWithUpdatedLineItem() throws Exception {
		UUID cartId = UUID.randomUUID();
		postItem(cartId, """
				{ "productId": "sku-42", "quantity": 2 }
				""");

		postItem(cartId, """
				{ "productId": "sku-42", "quantity": 1 }
				""")
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.quantity").value(3))
			.andExpect(jsonPath("$.lineTotal").value(59.97));

		mockMvc.perform(get("/carts/{cartId}/items", cartId))
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.total").value(59.97));
	}

	@Test
	void addingToOneCartLeavesAnotherCartUntouched() throws Exception {
		UUID cartA = UUID.randomUUID();
		UUID cartB = UUID.randomUUID();
		postItem(cartA, """
				{ "productId": "sku-42", "quantity": 2 }
				""");

		postItem(cartB, """
				{ "productId": "sku-42", "quantity": 1 }
				""")
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.quantity").value(1));

		mockMvc.perform(get("/carts/{cartId}/items", cartA))
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].quantity").value(2))
			.andExpect(jsonPath("$.total").value(39.98));
		mockMvc.perform(get("/carts/{cartId}/items", cartB))
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].quantity").value(1))
			.andExpect(jsonPath("$.total").value(19.99));

		assertThat(publisher.eventsFor(cartA)).hasSize(1);
		assertThat(publisher.eventsFor(cartB)).hasSize(1);
	}

	@ParameterizedTest
	@ValueSource(strings = {
			"{ \"productId\": \"sku-42\", \"quantity\": 0 }",
			"{ \"productId\": \"sku-42\", \"quantity\": -1 }",
			"{ \"productId\": \"sku-42\", \"quantity\": 1.5 }",
			"{ \"productId\": \"sku-42\", \"quantity\": \"two\" }",
			"{ \"productId\": \"sku-42\" }",
			"{ \"quantity\": 1 }",
			"{ \"productId\": \"  \", \"quantity\": 1 }",
			"not json" })
	void invalidBodyReturnsBadRequestProblemAndEmitsNothing(String body) throws Exception {
		UUID cartId = UUID.randomUUID();

		postItem(cartId, body)
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));

		assertThat(publisher.eventsFor(cartId)).isEmpty();
	}

	@Test
	void unknownProductReturnsNotFoundProblemAndEmitsNothing() throws Exception {
		UUID cartId = UUID.randomUUID();

		postItem(cartId, """
				{ "productId": "sku-nope", "quantity": 1 }
				""")
			.andExpect(status().isNotFound())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
			.andExpect(jsonPath("$.detail").value("Product sku-nope is not in the catalogue"));

		assertThat(publisher.eventsFor(cartId)).isEmpty();
	}

	@Test
	void nonUuidCartIdReturnsBadRequestProblem() throws Exception {
		postItem("not-a-uuid", """
				{ "productId": "sku-42", "quantity": 1 }
				""")
			.andExpect(status().isBadRequest())
			.andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON));
	}

}
