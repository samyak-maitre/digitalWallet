package com.samyak.digital_wallet.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI digitalWalletOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Digital Wallet Microservice API")
                        .description("High-concurrency digital wallet backend featuring pessimistic locking, deadlock prevention, double-entry audit logging, and Redis caching.")
                        .version("v1.0.0"));
    }
}