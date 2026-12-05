package com.trackunit.cart.events;

import java.util.concurrent.atomic.AtomicLong;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import com.trackunit.cart.domain.CartEvent;
import com.trackunit.cart.domain.ItemAdded;
import com.trackunit.cart.domain.ItemRemoved;

/**
 * Example consumer with its own state: running counts of units added and removed.
 */
@Component
public class AnalyticsListener implements EventListener {

	private static final Logger log = LoggerFactory.getLogger(AnalyticsListener.class);

	private final AtomicLong unitsAdded = new AtomicLong();

	private final AtomicLong unitsRemoved = new AtomicLong();

	@Override
	public void onEvent(CartEvent event) {
		switch (event) {
			case ItemAdded added -> unitsAdded.addAndGet(added.quantity());
			case ItemRemoved removed -> unitsRemoved.addAndGet(removed.quantity());
		}
		log.info("Analytics received {}; units added so far: {}, removed: {}", event, unitsAdded.get(),
				unitsRemoved.get());
	}

	public long unitsAdded() {
		return unitsAdded.get();
	}

	public long unitsRemoved() {
		return unitsRemoved.get();
	}

}
