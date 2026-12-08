package com.example.ticket_flow.event;

/**
 * Indicative availability shown to visitors. Hides the internal {@link SeatStatus}
 * so a new internal state does not change the public API.
 */
public enum SeatAvailability {

	AVAILABLE,
	UNAVAILABLE;

	/**
	 * Exhaustive on purpose (no {@code default}): a new {@link SeatStatus} constant
	 * fails compilation until it is mapped here.
	 */
	public static SeatAvailability from(SeatStatus status) {
		return switch (status) {
			case FREE -> AVAILABLE;
			case HELD, SOLD -> UNAVAILABLE;
		};
	}

}
