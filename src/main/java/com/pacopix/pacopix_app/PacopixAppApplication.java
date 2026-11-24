package com.pacopix.pacopix_app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class PacopixAppApplication {

	public static void main(String[] args) {
		SpringApplication.run(PacopixAppApplication.class, args);
	}

}
