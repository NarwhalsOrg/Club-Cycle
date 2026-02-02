package com.example.Club_Cycle;

import org.springframework.boot.SpringApplication;

public class TestClubCycleApplication {

	public static void main(String[] args) {
		SpringApplication.from(ClubCycleApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
