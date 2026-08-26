package com.dstack.deliverycalc.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
class OpenApiConfig {

    @Bean
    OpenAPI deliveryCalculatorOpenApi() {
        return new OpenAPI().info(new Info()
                .title("Delivery Calculator API")
                .description("Price quotes for courier delivery between Serbian cities. "
                        + "Amounts are integers in minor units (para, 1/100 RSD).")
                .version("v1"));
    }
}
