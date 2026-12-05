package com.trackunit.cart.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.catalog.TestCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;
import com.trackunit.cart.domain.InsufficientQuantityException;
import com.trackunit.cart.domain.ItemNotInCartException;
import com.trackunit.cart.domain.ItemRemoved;
import com.trackunit.cart.events.RecordingEventPublisher;
import com.trackunit.cart.persistence.InMemoryCartRepository;

class CartServiceRemoveTest {

	private final InMemoryCartRepository repository = new InMemoryCartRepository();

	private final RecordingEventPublisher publisher = new RecordingEventPublisher();

	private final ProductCatalog catalog = TestCatalog.of(new Product("sku-42", "Tracker", new BigDecimal("19.99")));

	private final CartService service = new CartService(repository, catalog, publisher);

	private UUID cartHolding(int quantity) {
		UUID cartId = UUID.randomUUID();
		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", quantity))));
		return cartId;
	}

	@Test
	void removingWholeLineSavesAndPublishesItemRemovedWithFullAmount() {
		UUID cartId = cartHolding(3);

		service.removeItem(cartId, "sku-42", null);

		assertThat(repository.findById(cartId).orElseThrow().items()).isEmpty();
		assertThat(publisher.events()).singleElement().isInstanceOfSatisfying(ItemRemoved.class, event -> {
			assertThat(event.eventId()).isNotNull();
			assertThat(event.cartId()).isEqualTo(cartId);
			assertThat(event.productId()).isEqualTo("sku-42");
			assertThat(event.quantity()).isEqualTo(3);
			assertThat(event.unitPrice()).isEqualTo(new BigDecimal("19.99"));
			assertThat(event.occurredAt()).isNotNull();
		});
	}

	@Test
	void partialRemovePublishesAmountRemovedNotNewTotal() {
		UUID cartId = cartHolding(3);

		service.removeItem(cartId, "sku-42", 1);

		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 2));
		assertThat(publisher.events()).singleElement()
			.isInstanceOfSatisfying(ItemRemoved.class, event -> assertThat(event.quantity()).isEqualTo(1));
	}

	@Test
	void unknownCartIsRejectedWithoutPublishing() {
		assertThatThrownBy(() -> service.removeItem(UUID.randomUUID(), "sku-42", null))
			.isInstanceOf(CartNotFoundException.class);
		assertThat(publisher.events()).isEmpty();
	}

	@Test
	void productNotInCartIsRejectedWithoutPublishing() {
		UUID cartId = cartHolding(2);

		assertThatThrownBy(() -> service.removeItem(cartId, "sku-7", null)).isInstanceOf(ItemNotInCartException.class);
		assertThat(publisher.events()).isEmpty();
	}

	@Test
	void removingMoreThanHeldLeavesStoredCartUnchangedAndPublishesNothing() {
		UUID cartId = cartHolding(2);

		assertThatThrownBy(() -> service.removeItem(cartId, "sku-42", 5))
			.isInstanceOf(InsufficientQuantityException.class);
		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 2));
		assertThat(publisher.events()).isEmpty();
	}

	@Test
	void nothingIsPublishedWhenSaveFails() {
		UUID cartId = UUID.randomUUID();
		FailingSaveRepository failingRepository = new FailingSaveRepository();
		failingRepository.save(new Cart(cartId, List.of(new CartItem("sku-42", 2))));
		failingRepository.failSaves = true;
		CartService failingService = new CartService(failingRepository, catalog, publisher);

		assertThatThrownBy(() -> failingService.removeItem(cartId, "sku-42", null))
			.isInstanceOf(IllegalStateException.class);
		assertThat(publisher.events()).isEmpty();
	}

	private static class FailingSaveRepository extends InMemoryCartRepository {

		boolean failSaves;

		@Override
		public void save(Cart cart) {
			if (failSaves) {
				throw new IllegalStateException("disk full");
			}
			super.save(cart);
		}

	}

}
