package com.example.ticket_flow;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class FlywayBaselineIT {

	@Autowired
	private JdbcTemplate jdbcTemplate;

	@Test
	void baselineMigrationWasApplied() {
		Integer applied = jdbcTemplate.queryForObject(
				"SELECT count(*) FROM flyway_schema_history WHERE version = '1' AND success = true",
				Integer.class);

		assertThat(applied).isEqualTo(1);
	}

	@Test
	void databaseRunsPinnedPostgresMajorVersion() {
		Integer majorVersion = jdbcTemplate.queryForObject(
				"SELECT current_setting('server_version_num')::int / 10000",
				Integer.class);

		assertThat(majorVersion).isEqualTo(18);
	}

}
