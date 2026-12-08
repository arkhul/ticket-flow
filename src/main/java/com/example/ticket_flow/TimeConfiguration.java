package com.example.ticket_flow;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The application's single time source. Inject {@link Clock} instead of calling
 * {@code Instant.now()} so tests and expiry logic share one notion of "now".
 */
@Configuration
public class TimeConfiguration {

	@Bean
	public Clock clock() {
		return Clock.systemUTC();
	}

}
