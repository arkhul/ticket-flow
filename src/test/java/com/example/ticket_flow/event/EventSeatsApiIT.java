package com.example.ticket_flow.event;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;

import com.example.ticket_flow.IntegrationTest;
import jakarta.persistence.EntityManagerFactory;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.assertj.MockMvcTester;
import org.springframework.test.web.servlet.assertj.MvcTestResult;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Proves {@code GET /api/events/{eventId}/seats} end to end on real PostgreSQL, as an
 * anonymous caller.
 *
 * <p>MockMvc runs the request on the test thread, inside the rolled-back test transaction,
 * so seats changed with {@link JdbcTemplate} are visible to the endpoint. Such changes must
 * happen before the first request of the method: the persistence context lives for the whole
 * method and a query does not overwrite entities it already manages.
 */
@IntegrationTest
@Transactional
class EventSeatsApiIT {

	@Autowired
	private MockMvcTester mvc;

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Autowired
	private EntityManagerFactory entityManagerFactory;

	@Test
	void returnsEventAndAllSeatsAsAvailable() {
		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();

		assertThat(result).hasStatusOk().hasContentTypeCompatibleWith(MediaType.APPLICATION_JSON);
		assertThat(result.getResponse().getHeader("Cache-Control")).contains("no-store");
		assertThat(result).bodyJson().extractingPath("$.eventId").isEqualTo(1);
		assertThat(result).bodyJson().extractingPath("$.name").isEqualTo("TicketFlow Demo: Club Concert");
		assertThat(result).bodyJson().extractingPath("$.venue").isEqualTo("Demo Club");
		assertThat(result).bodyJson().extractingPath("$.startsAt").isEqualTo("2027-03-12T19:00:00Z");
		assertThat(result).bodyJson().extractingPath("$.availabilityAsOf").asString()
				.satisfies(value -> assertThat(Instant.parse(value)).isNotNull());
		assertThat(result).bodyJson().extractingPath("$.seats").asArray().hasSize(100);
		assertThat(result).bodyJson().extractingPath("$.seats[*].availability").asArray()
				.containsOnly("AVAILABLE");
	}

	@Test
	@Transactional(propagation = Propagation.NOT_SUPPORTED)
	void servesSeatsOutsideTestTransaction() {
		// Runs like production: no test transaction, so the service opens and closes its own
		// read-only one, and touching a lazy association during JSON serialisation fails here.
		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson().extractingPath("$.seats").asArray().hasSize(100);
	}

	@Test
	void ordersSeatsBySectorRowAndNumericSeatNumber() {
		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson().extractingPath("$.seats[0].sector").isEqualTo("A");
		assertThat(result).bodyJson().extractingPath("$.seats[0].row").isEqualTo(1);
		assertThat(result).bodyJson().extractingPath("$.seats[0].number").isEqualTo(1);
		// Text ordering would put 10 right after 1.
		assertThat(result).bodyJson().extractingPath("$.seats[1].number").isEqualTo(2);
		assertThat(result).bodyJson().extractingPath("$.seats[9].number").isEqualTo(10);
		assertThat(result).bodyJson().extractingPath("$.seats[99].sector").isEqualTo("B");
		assertThat(result).bodyJson().extractingPath("$.seats[99].row").isEqualTo(5);
		assertThat(result).bodyJson().extractingPath("$.seats[99].number").isEqualTo(10);
	}

	@Test
	void returnsOnlySeatsOfTheRequestedEvent() {
		MvcTestResult event1 = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();
		MvcTestResult event2 = mvc.get().uri("/api/events/{eventId}/seats", 2).exchange();

		assertThat(event1).bodyJson().extractingPath("$.seats[*].sector").asArray().containsOnly("A", "B");
		assertThat(event2).hasStatusOk();
		assertThat(event2).bodyJson().extractingPath("$.seats").asArray().hasSize(100);
		assertThat(event2).bodyJson().extractingPath("$.seats[*].sector").asArray()
				.containsOnly("Balcony", "Floor");
	}

	@Test
	void showsHeldAndSoldSeatsAsUnavailable() {
		Integer heldId = seatId(1, "A", 1, 1);
		Integer soldId = seatId(1, "B", 5, 10);
		jdbcTemplate.update("UPDATE seat SET status = 'HELD' WHERE id = ?", heldId);
		jdbcTemplate.update("UPDATE seat SET status = 'SOLD' WHERE id = ?", soldId);

		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();

		assertThat(result).hasStatusOk();
		assertThat(result).bodyJson()
				.extractingPath("$.seats[?(@.availability == 'UNAVAILABLE')].seatId").asArray()
				.containsExactlyInAnyOrder(heldId, soldId);
		assertThat(result).bodyJson()
				.extractingPath("$.seats[?(@.availability == 'AVAILABLE')]").asArray()
				.hasSize(98);
	}

	@Test
	void loadsEventAndSeatsWithExactlyTwoQueries() {
		Statistics statistics = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
		statistics.clear();

		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 1).exchange();

		assertThat(result).hasStatusOk();
		assertThat(statistics.getPrepareStatementCount()).isEqualTo(2);
	}

	@Test
	void unknownEventIsNotFoundProblem() {
		MvcTestResult result = mvc.get().uri("/api/events/{eventId}/seats", 999).exchange();

		assertThat(result).hasStatus(HttpStatus.NOT_FOUND)
				.hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
		assertThat(result).bodyJson().extractingPath("$.status").isEqualTo(404);
	}

	@Test
	void nonNumericEventIdIsBadRequest() {
		MvcTestResult result = mvc.get().uri("/api/events/abc/seats").exchange();

		assertThat(result).hasStatus(HttpStatus.BAD_REQUEST)
				.hasContentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON);
	}

	private Integer seatId(long eventId, String sector, int row, int number) {
		return jdbcTemplate.queryForObject(
				"SELECT id FROM seat WHERE event_id = ? AND sector = ? AND row_no = ? AND seat_no = ?",
				Integer.class, eventId, sector, row, number);
	}

}
