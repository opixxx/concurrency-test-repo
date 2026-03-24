package com.raceconditiontest;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.ContextConfiguration;

import com.raceconditiontest.acceptance.config.MySqlTestContainersConfig;

@SpringBootTest
@ActiveProfiles("test")
@ContextConfiguration(initializers = MySqlTestContainersConfig.class)
class RaceConditionTestApplicationTests {

	@Test
	void contextLoads() {
	}
}