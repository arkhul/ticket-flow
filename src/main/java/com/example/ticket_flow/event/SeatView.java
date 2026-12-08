package com.example.ticket_flow.event;

/**
 * One seat as shown to visitors.
 */
public record SeatView(long seatId, String sector, int row, int number, SeatAvailability availability) {

	/**
	 * Built from the seat's own columns only; never touches the lazy {@link Seat#getEvent()}.
	 */
	static SeatView from(Seat seat) {
		return new SeatView(seat.getId(), seat.getSector(), seat.getRowNo(), seat.getSeatNo(),
				SeatAvailability.from(seat.getStatus()));
	}

}
