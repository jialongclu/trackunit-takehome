package com.trackunit.cart.persistence;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Optional;
import java.util.UUID;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Repository;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.trackunit.cart.domain.Cart;

/**
 * Stores each cart as {@code <cartId>.json}. Writes go to a temp file that is then moved into
 * place atomically, so a crash never leaves a half-written cart.
 */
@Repository
public class JsonFileCartRepository implements CartRepository {

	private final Path dir;

	private final ObjectMapper objectMapper = new ObjectMapper();

	public JsonFileCartRepository(@Value("${cart.storage.dir}") Path dir) {
		this.dir = dir;
	}

	@Override
	public Optional<Cart> findById(UUID cartId) {
		Path file = fileFor(cartId);
		if (!Files.exists(file)) {
			return Optional.empty();
		}
		try {
			return Optional.of(objectMapper.readValue(file.toFile(), StoredCart.class).toCart());
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Failed to read cart " + cartId, ex);
		}
	}

	@Override
	public void save(Cart cart) {
		try {
			Files.createDirectories(dir);
			Path temp = Files.createTempFile(dir, cart.id().toString(), ".tmp");
			try {
				objectMapper.writeValue(temp.toFile(), StoredCart.from(cart));
				Files.move(temp, fileFor(cart.id()), StandardCopyOption.ATOMIC_MOVE,
						StandardCopyOption.REPLACE_EXISTING);
			}
			finally {
				Files.deleteIfExists(temp);
			}
		}
		catch (IOException ex) {
			throw new UncheckedIOException("Failed to save cart " + cart.id(), ex);
		}
	}

	private Path fileFor(UUID cartId) {
		return dir.resolve(cartId + ".json");
	}

}
