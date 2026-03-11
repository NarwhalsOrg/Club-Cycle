package com.example.Club_Cycle;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SpringBootApplication
public class ClubCycleApplication {
	@GetMapping("/")
	public String hello() {	
		return "Hello, World!";
	}

	public static void main(String[] args) {
		SpringApplication.run(ClubCycleApplication.class, args);
	}

}
