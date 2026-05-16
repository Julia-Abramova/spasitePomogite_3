package org.example.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI magBitvaOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("MagBitva Mission Archive API")
                        .description("HTTP API архивного веб-хаба миссий")
                        .version("1.0"));
    }
}
