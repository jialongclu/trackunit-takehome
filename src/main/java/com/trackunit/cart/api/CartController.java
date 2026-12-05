package com.trackunit.cart.api;

import java.util.UUID;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
