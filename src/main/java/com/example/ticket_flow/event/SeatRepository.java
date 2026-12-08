package com.example.ticket_flow.event;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

public interface SeatRepository extends JpaRepository<Seat, Long> {

	/**
	 * Seats of one event in display order. Filters on the {@code event_id} column
	 * without loading the {@link Event}, so callers must not touch {@link Seat#getEvent()}.
	 */
	List<Seat> findByEventIdOrderBySectorAscRowNoAscSeatNoAsc(Long eventId);

}
