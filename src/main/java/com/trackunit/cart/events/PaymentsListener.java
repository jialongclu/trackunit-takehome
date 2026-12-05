package com.trackunit.cart.events;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.trackunit.cart.domain.CartEvent;

/**
 * Example consumer standing in for the payments service.
 */
@Component
public class PaymentsListener implements EventListener {

	private static final Logger log = LoggerFactory.getLogger(PaymentsListener.class);

	@Override
	public void onEvent(CartEvent event) {
		log.info("Payments received {}", event);
	}

}
