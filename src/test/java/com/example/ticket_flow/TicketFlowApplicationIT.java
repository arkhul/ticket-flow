package com.example.ticket_flow;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@SpringBootTest
@Import(TestcontainersConfiguration.class)
class TicketFlowApplicationIT {

	@Test
	void contextLoads() {
	}

}
