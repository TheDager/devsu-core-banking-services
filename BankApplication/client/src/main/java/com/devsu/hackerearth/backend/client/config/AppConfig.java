package com.devsu.hackerearth.backend.client.config;

import java.util.concurrent.Executor;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.web.client.RestTemplate;

import io.swagger.v3.oas.models.servers.Server;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
@EnableAsync
public class AppConfig {

  @Bean
  public RestTemplate restTemplate() {
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(500);
    factory.setReadTimeout(500);
    return new RestTemplate(factory);
  }

  @Bean(name = "clientSyncExecutor")
  public Executor clientSyncExecutor() {
    ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
    executor.setCorePoolSize(2);
    executor.setMaxPoolSize(4);
    executor.setQueueCapacity(100);
    executor.setThreadNamePrefix("client-sync");
    executor.setDaemon(true);
    executor.initialize();
    return executor;
  }

  @Bean
  public OpenAPI clientOpenAPI() {
    return new OpenAPI()
        .info(
            new Info()
                .title("Client API")
                .version("1.0")
                .description("Microservicio de clientes."))
        .addServersItem(new Server().url("http://localhost:8001").description("local"));
  }
}
