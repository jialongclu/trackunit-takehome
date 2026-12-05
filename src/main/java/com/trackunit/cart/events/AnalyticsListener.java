package com.trackunit.cart.events;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.trackunit.cart.domain.CartEvent;
import com.trackunit.cart.domain.ItemAdded;

/**
 * Example consumer with its own state: a running count of units added.
 */
@Component
public class AnalyticsListener implements EventListener {

	private static final Logger log = LoggerFactory.getLogger(AnalyticsListener.class);

	private final AtomicLong unitsAdded = new AtomicLong();

	@Override
	public void onEvent(CartEvent event) {
		switch (event) {
			case ItemAdded added -> unitsAdded.addAndGet(added.quantity());
		}
		log.info("Analytics received {}; units added so far: {}", event, unitsAdded.get());
	}

	public long unitsAdded() {
		return unitsAdded.get();
	}

}
