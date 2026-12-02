package com.interview.turn_performance;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:turn-performance-context-test;DB_CLOSE_DELAY=-1")
class TurnPerformanceApplicationTests {

	@Test
	void contextLoads() {
	}

}
