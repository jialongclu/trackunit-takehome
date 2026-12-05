package com.trackunit.cart.events;

import com.trackunit.cart.domain.CartEvent;

public interface EventListener {

	void onEvent(CartEvent event);

}
