package com.team4.LaboratoryManagement;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LaboratoryManagementApplication {

	public static void main(String[] args) {
		SpringApplication.run(LaboratoryManagementApplication.class, args);
	}

}
