package io.reflectoring.buckpal;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfiguration {

	@Bean
	public OpenAPI buckPalOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("BuckPal SW2 API")
						.version("1.0.0")
						.description("API REST de transferencias, depósitos y consulta de saldo bajo Arquitectura Hexagonal."));
	}

}
