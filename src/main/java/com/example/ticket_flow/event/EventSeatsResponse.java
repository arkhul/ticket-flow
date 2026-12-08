package com.example.ticket_flow.event;

import java.time.Instant;
import java.util.List;

/**
 * Public response of {@code GET /api/events/{eventId}/seats}. Availability is indicative
 * and valid as of {@code availabilityAsOf}; only a reservation attempt gives a binding answer.
 */
public record EventSeatsResponse(long eventId, String name, String venue, Instant startsAt,
		Instant availabilityAsOf, List<SeatView> seats) {

}
