package com.example.ticket_flow;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;

/**
 * The one context configuration for every {@code *IT} integration test: the full
 * application on a real PostgreSQL container, with MockMvc available.
 *
 * <p>Rules for every integration test:
 * <ul>
 * <li><b>One shared context.</b> Annotate the test class with {@code @IntegrationTest}
 * and add no other context customisation (no extra properties, {@code @Import},
 * {@code @MockitoBean}, profiles). Any difference creates a second Spring context and
 * a second database container.</li>
 * <li><b>Seeded events are read-only fixtures.</b> Events 1 and 2 and their seats
 * (from {@code V3__seed_demo_events.sql}) may be changed only inside a rolled-back
 * {@code @Transactional} test. A test that must commit creates its own event and
 * seats and never touches the seeded rows.</li>
 * </ul>
 */
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@SpringBootTest(properties = {
		"spring.jpa.properties.hibernate.generate_statistics=true",
		"logging.level.org.hibernate.engine.internal.StatisticalLoggingSessionEventListener=WARN"
})
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
public @interface IntegrationTest {

}
