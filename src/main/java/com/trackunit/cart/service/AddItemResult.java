package com.trackunit.cart.service;

/**
 * @param created true when the add created a new line, false when it merged into an existing one
 */
public record AddItemResult(CartView.Line line, boolean created) {
}
