package com.trackunit.cart.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.catalog.TestCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;
import com.trackunit.cart.domain.ItemAdded;
import com.trackunit.cart.events.RecordingEventPublisher;
import com.trackunit.cart.persistence.InMemoryCartRepository;

class CartServiceAddTest {

	private final InMemoryCartRepository repository = new InMemoryCartRepository();

	private final RecordingEventPublisher publisher = new RecordingEventPublisher();

	private final ProductCatalog catalog = TestCatalog.of(new Product("sku-42", "Tracker", new BigDecimal("19.99")));

	private final CartService service = new CartService(repository, catalog, publisher);

	@Test
	void addingToUnknownCartCreatesItWithANewLine() {
		UUID cartId = UUID.randomUUID();

		AddItemResult result = service.addItem(cartId, "sku-42", 2);

		assertThat(result.created()).isTrue();
		assertThat(result.line()).isEqualTo(
				new CartView.Line("sku-42", "Tracker", 2, new BigDecimal("19.99"), new BigDecimal("39.98")));
		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 2));
	}

	@Test
	void addingExistingProductMergesAndReportsNotCreated() {
		UUID cartId = UUID.randomUUID();
		service.addItem(cartId, "sku-42", 2);

		AddItemResult result = service.addItem(cartId, "sku-42", 3);

		assertThat(result.created()).isFalse();
		assertThat(result.line().quantity()).isEqualTo(5);
		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 5));
	}

	@Test
	void publishesOneItemAddedWithAmountAddedAndCataloguePrice() {
		UUID cartId = UUID.randomUUID();
		service.addItem(cartId, "sku-42", 2);

		service.addItem(cartId, "sku-42", 3);

		assertThat(publisher.events()).hasSize(2);
		assertThat(publisher.events().get(1)).isInstanceOfSatisfying(ItemAdded.class, event -> {
			assertThat(event.eventId()).isNotNull();
			assertThat(event.cartId()).isEqualTo(cartId);
			assertThat(event.productId()).isEqualTo("sku-42");
			assertThat(event.quantity()).isEqualTo(3);
			assertThat(event.unitPrice()).isEqualTo(new BigDecimal("19.99"));
			assertThat(event.occurredAt()).isNotNull();
		});
	}

	@Test
	void unknownProductIsRejectedWithoutSavingOrPublishing() {
		UUID cartId = UUID.randomUUID();

		assertThatThrownBy(() -> service.addItem(cartId, "sku-nope", 1)).isInstanceOf(ProductNotFoundException.class);
		assertThat(repository.findById(cartId)).isEmpty();
		assertThat(publisher.events()).isEmpty();
	}

	@Test
	void nothingIsPublishedWhenSaveFails() {
		InMemoryCartRepository failingRepository = new InMemoryCartRepository() {
			@Override
			public void save(Cart cart) {
				throw new IllegalStateException("disk full");
			}
		};
		CartService failingService = new CartService(failingRepository, catalog, publisher);

		assertThatThrownBy(() -> failingService.addItem(UUID.randomUUID(), "sku-42", 1))
			.isInstanceOf(IllegalStateException.class);
		assertThat(publisher.events()).isEmpty();
	}

}
