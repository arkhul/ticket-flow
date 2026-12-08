package com.example.ticket_flow.event;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "seat")
public class Seat {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumn(name = "event_id", nullable = false)
	private Event event;

	@Column(nullable = false, length = 50)
	private String sector;

	@Column(name = "row_no", nullable = false)
	private Integer rowNo;

	@Column(name = "seat_no", nullable = false)
	private Integer seatNo;

	@Enumerated(EnumType.STRING)
	@Column(nullable = false, length = 16)
	private SeatStatus status;

	protected Seat() {
	}

	public Long getId() {
		return id;
	}

	public Event getEvent() {
		return event;
	}

	public String getSector() {
		return sector;
	}

	public Integer getRowNo() {
		return rowNo;
	}

	public Integer getSeatNo() {
		return seatNo;
	}

	public SeatStatus getStatus() {
		return status;
	}

}
