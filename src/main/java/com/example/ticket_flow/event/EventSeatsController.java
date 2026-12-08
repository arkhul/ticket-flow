package com.example.ticket_flow.event;

import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

/**
 * Anonymous seat browsing. Responses are never cached, so availability stays fresh.
 */
@RestController
public class EventSeatsController {

	private final EventSeatsService eventSeatsService;

	public EventSeatsController(EventSeatsService eventSeatsService) {
		this.eventSeatsService = eventSeatsService;
	}

	@GetMapping("/api/events/{eventId}/seats")
	public ResponseEntity<EventSeatsResponse> getSeats(@PathVariable long eventId) {
		return ResponseEntity.ok()
				.cacheControl(CacheControl.noStore())
				.body(eventSeatsService.getSeats(eventId));
	}

}
