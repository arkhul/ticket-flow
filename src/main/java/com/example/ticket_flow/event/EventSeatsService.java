package com.example.ticket_flow.event;

import java.time.Clock;
import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Read side of seat browsing: one event and its seats in one read-only transaction.
 */
@Service
public class EventSeatsService {

	private final EventRepository eventRepository;

	private final SeatRepository seatRepository;

	private final Clock clock;

	public EventSeatsService(EventRepository eventRepository, SeatRepository seatRepository, Clock clock) {
		this.eventRepository = eventRepository;
		this.seatRepository = seatRepository;
		this.clock = clock;
	}

	/**
	 * Takes the timestamp before reading seats, so the data is never older than it claims.
	 * Runs exactly two SQL queries: the event and its seats.
	 */
	@Transactional(readOnly = true)
	public EventSeatsResponse getSeats(long eventId) {
		Instant availabilityAsOf = Instant.now(clock);
		Event event = eventRepository.findById(eventId)
				.orElseThrow(() -> new EventNotFoundException(eventId));
		List<SeatView> seats = seatRepository.findByEventIdOrderBySectorAscRowNoAscSeatNoAsc(eventId)
				.stream()
				.map(SeatView::from)
				.toList();
		return new EventSeatsResponse(event.getId(), event.getName(), event.getVenue(), event.getStartsAt(),
				availabilityAsOf, seats);
	}

}
