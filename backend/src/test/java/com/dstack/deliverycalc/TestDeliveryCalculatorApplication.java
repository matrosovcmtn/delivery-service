package com.dstack.deliverycalc;

import org.springframework.boot.SpringApplication;

public class TestDeliveryCalculatorApplication {

	public static void main(String[] args) {
		SpringApplication.from(DeliveryCalculatorApplication::main).with(TestcontainersConfiguration.class).run(args);
	}

}
