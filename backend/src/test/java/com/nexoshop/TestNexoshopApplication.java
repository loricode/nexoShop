package com.nexoshop;

import org.springframework.boot.SpringApplication;

public class TestNexoshopApplication {

	public static void main(String[] args) {
		SpringApplication.from(NexoshopApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
