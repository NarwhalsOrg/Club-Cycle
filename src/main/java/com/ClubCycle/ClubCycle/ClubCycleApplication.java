package com.ClubCycle.ClubCycle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;



/**
 * Main application class for ClubCycle. This class serves as the entry point for the Spring Boot application.
 * It is annotated with @SpringBootApplication, which is a convenience annotation that adds:
 * - @Configuration: Marks the class as a source of bean definitions for the application context.
 * - @EnableAutoConfiguration: Enables Spring Boot's auto-configuration mechanism, which automatically configures Spring application based on the dependencies present in the classpath.
 * - @ComponentScan: Enables component scanning, allowing Spring to discover and register beans in the application context.
 * 
 * @author Vibhusahu
 * @version 1.0
 * @created 2026-02-01
 * @updated 2026-04-15
 */
@SpringBootApplication
public class ClubCycleApplication {

	public static void main(String[] args) {
		SpringApplication.run(ClubCycleApplication.class, args);
	}

}
