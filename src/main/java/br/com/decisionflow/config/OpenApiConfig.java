package br.com.decisionflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// Personaliza o cabeçalho do Swagger UI; os endpoints são descobertos pelo springdoc a partir dos controllers.
@Configuration
public class OpenApiConfig {

    // Definir o título, a versão e a descrição da API no lugar dos valores padrão do springdoc
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI().info(new Info().title("DecisionFlow API").version("1.0").description("API para simular a análise de solicitações de crédito, com decisão de aprovação, reprovação ou análise manual."));
    }
}
