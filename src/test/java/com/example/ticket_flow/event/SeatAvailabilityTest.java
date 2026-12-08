package com.example.ticket_flow.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;

import org.junit.jupiter.api.Test;

/**
 * Pins the rule that turns the internal seat state into the public, indicative availability.
 */
class SeatAvailabilityTest {

	@Test
	void freeSeatIsAvailable() {
		assertThat(SeatAvailability.from(SeatStatus.FREE)).isEqualTo(SeatAvailability.AVAILABLE);
	}

	@Test
	void heldSeatIsUnavailable() {
		assertThat(SeatAvailability.from(SeatStatus.HELD)).isEqualTo(SeatAvailability.UNAVAILABLE);
	}

	@Test
	void soldSeatIsUnavailable() {
		assertThat(SeatAvailability.from(SeatStatus.SOLD)).isEqualTo(SeatAvailability.UNAVAILABLE);
	}

	@Test
	void everyStatusIsMapped() {
		for (SeatStatus status : SeatStatus.values()) {
			assertThatCode(() -> SeatAvailability.from(status)).doesNotThrowAnyException();
		}
	}

}
