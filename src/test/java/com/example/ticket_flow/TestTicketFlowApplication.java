package com.example.ticket_flow;

import org.springframework.boot.SpringApplication;

public class TestTicketFlowApplication {

	public static void main(String[] args) {
		SpringApplication.from(TicketFlowApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
