package br.com.raizesdonordeste.api.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuração do Swagger/OpenAPI 3.0.
 * Acesse: http://localhost:8080/swagger-ui.html
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Raízes do Nordeste — API Back-end")
                        .description("API RESTful para gerenciamento da rede de lanchonetes Raízes do Nordeste. " +
                                "Projeto Multidisciplinar Trilha Back-End — UNINTER 2026/1. " +
                                "Aluno: Luiz Augusto Andrielli (RU: 4679100)")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Luiz Augusto Andrielli")
                                .email("4679100@aluno.uninter.com")))
                .addSecurityItem(new SecurityRequirement().addList("Bearer Authentication"))
                .components(new Components()
                        .addSecuritySchemes("Bearer Authentication",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Informe o token JWT no formato: Bearer {token}")));
    }
}
