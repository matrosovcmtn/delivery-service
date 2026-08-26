package com.dstack.deliverycalc;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

@Import(TestcontainersConfiguration.class)
@SpringBootTest
class DeliveryCalculatorApplicationTests {

	@Test
	void contextLoads() {
	}

}
