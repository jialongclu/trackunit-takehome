package com.trackunit.cart.catalog;

import java.math.BigDecimal;

public record Product(String id, String name, BigDecimal unitPrice) {
}
