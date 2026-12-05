package com.trackunit.cart.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

import com.trackunit.cart.catalog.Product;
import com.trackunit.cart.catalog.ProductCatalog;
import com.trackunit.cart.domain.Cart;
import com.trackunit.cart.domain.CartItem;

/**
 * A cart priced from the current catalogue. Money is 2 decimal places, rounded HALF_UP.
 */
public record CartView(List<Line> items, BigDecimal total) {

	public record Line(String productId, String name, int quantity, BigDecimal unitPrice, BigDecimal lineTotal) {

		static Line of(CartItem item, Product product) {
			BigDecimal lineTotal = money(product.unitPrice().multiply(BigDecimal.valueOf(item.quantity())));
			return new Line(item.productId(), product.name(), item.quantity(), money(product.unitPrice()), lineTotal);
		}

	}

	public static CartView of(Cart cart, ProductCatalog catalog) {
		List<Line> lines = cart.items().stream().map(item -> Line.of(item, productFor(item, catalog))).toList();
		BigDecimal total = money(lines.stream().map(Line::lineTotal).reduce(BigDecimal.ZERO, BigDecimal::add));
		return new CartView(lines, total);
	}

	private static Product productFor(CartItem item, ProductCatalog catalog) {
		return catalog.findById(item.productId())
			.orElseThrow(() -> new IllegalStateException("Product " + item.productId() + " is no longer in the catalogue"));
	}

	static BigDecimal money(BigDecimal amount) {
		return amount.setScale(2, RoundingMode.HALF_UP);
	}

}
