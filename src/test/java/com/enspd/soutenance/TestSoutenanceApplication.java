package com.enspd.soutenance;

import org.springframework.boot.SpringApplication;

public class TestSoutenanceApplication {

	public static void main(String[] args) {
		SpringApplication.from(SoutenanceApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
