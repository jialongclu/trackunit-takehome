package com.trackunit.cart.api;

import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trackunit.cart.service.AddItemResult;
import com.trackunit.cart.service.CartService;
import com.trackunit.cart.service.CartView;

@RestController
@RequestMapping("/carts/{cartId}/items")
public class CartController {

	private final CartService cartService;

	public CartController(CartService cartService) {
		this.cartService = cartService;
	}

	@GetMapping
	public CartView getItems(@PathVariable UUID cartId) {
		return cartService.getCart(cartId);
	}

	/**
	 * 201 when the product gets a new line, 200 when it merges into an existing one.
	 */
	@PostMapping
	public ResponseEntity<CartView.Line> addItem(@PathVariable UUID cartId, @Valid @RequestBody AddItemRequest request) {
		AddItemResult result = cartService.addItem(cartId, request.productId(), request.quantity());
		return ResponseEntity.status(result.created() ? HttpStatus.CREATED : HttpStatus.OK).body(result.line());
	}

}
