package com.example.ticket_flow.event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.example.ticket_flow.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;

/**
 * Proves the event/seat migrations, the demo seed and the constraints later slices rely on.
 * Context startup itself proves Hibernate's {@code ddl-auto=validate} accepted the mapping.
 *
 * <p>After a constraint violation PostgreSQL aborts the whole transaction, so each expected
 * failure is in its own test method and is its last statement.
 */
@IntegrationTest
@Transactional
class SeedDataIT {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void eventAndSeedMigrationsWereApplied() {
		Integer applied = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM flyway_schema_history WHERE version IN ('2', '3') AND success = true",
				Integer.class);

		assertThat(applied).isEqualTo(2);
	}

	@Test
	void seedsTwoEventsWithOneHundredSeatsEach() {
		Integer events = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM event WHERE id IN (1, 2)", Integer.class);
		Integer event1Seats = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM seat WHERE event_id = 1", Integer.class);
		Integer event2Seats = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM seat WHERE event_id = 2", Integer.class);

		assertThat(events).isEqualTo(2);
		assertThat(event1Seats).isEqualTo(100);
		assertThat(event2Seats).isEqualTo(100);
	}

	@Test
	void everySeededSeatIsFree() {
		Integer notFree = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM seat WHERE event_id IN (1, 2) AND status <> 'FREE'", Integer.class);

		assertThat(notFree).isZero();
	}

	@Test
	void rejectsSecondSeatAtSamePosition() {
		assertThatThrownBy(() -> jdbcTemplate.update(
				"INSERT INTO seat (event_id, sector, row_no, seat_no) VALUES (1, 'A', 1, 1)"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

	@Test
	void rejectsUnknownSeatStatus() {
		assertThatThrownBy(() -> jdbcTemplate.update(
				"UPDATE seat SET status = 'LOST' WHERE event_id = 1 AND sector = 'A' AND row_no = 1 AND seat_no = 1"))
				.isInstanceOf(DataIntegrityViolationException.class);
	}

}
