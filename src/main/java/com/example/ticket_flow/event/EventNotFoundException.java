package com.example.ticket_flow.event;

import org.springframework.http.HttpStatus;
import org.springframework.web.ErrorResponseException;

/**
 * An unknown event id. Spring MVC renders it as a 404 {@code application/problem+json} response.
 */
public class EventNotFoundException extends ErrorResponseException {

	public EventNotFoundException(long eventId) {
		super(HttpStatus.NOT_FOUND);
		setDetail("Event " + eventId + " does not exist");
	}

}
