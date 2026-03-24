package com.raceconditiontest.acceptance.config;

import org.springframework.boot.test.util.TestPropertyValues;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.lifecycle.Startables;

public class MySqlTestContainersConfig
	implements ApplicationContextInitializer<ConfigurableApplicationContext> {

	public static final MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
		.withDatabaseName("racecondition")
		.withUsername("test")
		.withPassword("test");

	static {
		Startables.deepStart(mysql).join();
	}

	@Override
	public void initialize(ConfigurableApplicationContext context) {
		TestPropertyValues.of(
			"spring.datasource.url=" + mysql.getJdbcUrl(),
			"spring.datasource.username=" + mysql.getUsername(),
			"spring.datasource.password=" + mysql.getPassword(),
			"spring.datasource.driver-class-name=" + mysql.getDriverClassName(),
			"spring.jpa.hibernate.ddl-auto=create-drop"
		).applyTo(context.getEnvironment());
	}
}