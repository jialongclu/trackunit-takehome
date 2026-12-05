package com.trackunit.cart.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;

class JsonFileCartRepositoryTest {

	@TempDir
	Path dir;

	@Test
	void cartSurvivesANewRepositoryInstance() {
		UUID cartId = UUID.randomUUID();
		new JsonFileCartRepository(dir)
			.save(new Cart(cartId, List.of(new CartItem("sku-42", 2), new CartItem("sku-7", 1))));

		JsonFileCartRepository restarted = new JsonFileCartRepository(dir);

		assertThat(restarted.findById(cartId)).hasValueSatisfying(cart -> {
			assertThat(cart.id()).isEqualTo(cartId);
			assertThat(cart.items()).containsExactly(new CartItem("sku-42", 2), new CartItem("sku-7", 1));
		});
	}

	@Test
	void unknownCartIsEmpty() {
		assertThat(new JsonFileCartRepository(dir).findById(UUID.randomUUID())).isEmpty();
	}

	@Test
	void saveOverwritesPreviousVersionAndLeavesNoTempFiles() throws IOException {
		UUID cartId = UUID.randomUUID();
		JsonFileCartRepository repository = new JsonFileCartRepository(dir);
		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", 2))));

		repository.save(new Cart(cartId, List.of(new CartItem("sku-42", 5))));

		assertThat(repository.findById(cartId).orElseThrow().items()).containsExactly(new CartItem("sku-42", 5));
		try (Stream<Path> files = Files.list(dir)) {
			assertThat(files).map(path -> path.getFileName().toString()).containsExactly(cartId + ".json");
		}
	}

	@Test
	void createsStorageDirectoryIfMissing() {
		Path nested = dir.resolve("a/b");
		UUID cartId = UUID.randomUUID();

		new JsonFileCartRepository(nested).save(new Cart(cartId));

		assertThat(Files.exists(nested.resolve(cartId + ".json"))).isTrue();
	}

}
