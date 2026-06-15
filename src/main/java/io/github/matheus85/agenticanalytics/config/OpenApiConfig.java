package io.github.matheus85.agenticanalytics.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    OpenAPI agenticAnalyticsOpenAPI() {
        return new OpenAPI().info(new Info()
            .title("Agentic Analytics API")
            .description("Sistema multi-agente para análise de chamados de suporte em linguagem natural")
            .version("1.0.0"));
    }
}
