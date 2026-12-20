package com.devsu.hackerearth.backend.account.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class OpenApiConfig {


  @Bean
  public OpenAPI clientOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Account API")
                .version("1.0")
                .description("Microservicio de cuentas, movimientos y estado de cuenta."))
        .addServersItem(new Server().url("http://localhost:8000").description("local"));
  }
}
