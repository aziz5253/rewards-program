package com.retailer.rewards;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
/**
 * Main entry point for the Customer Rewards Program application.
 *
 * <p>This Spring Boot application provides RESTful endpoints for calculating
 * customer reward points based on their purchase transactions.</p>
 *
 * @author Aziz Shabbir Hotelwala
 * @version 1.0.0
 */

@SpringBootApplication
public class RewardsProgramApplication {

	public static void main(String[] args) {
		SpringApplication.run(RewardsProgramApplication.class, args);
	}

}
