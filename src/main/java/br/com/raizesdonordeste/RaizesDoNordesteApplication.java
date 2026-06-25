package br.com.raizesdonordeste;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Ponto de entrada da aplicação Back-end.
 * Rede "Raízes do Nordeste" — Projeto Multidisciplinar UNINTER 2026/1
 * Trilha: Back-End | Aluno: Luiz Augusto Andrielli — RU: 4679100
 *
 * Após iniciar, acesse:
 *   Swagger UI:   http://localhost:8080/swagger-ui.html
 *   H2 Console:   http://localhost:8080/h2-console
 *   API Docs:     http://localhost:8080/api-docs
 */
@SpringBootApplication
public class RaizesDoNordesteApplication {

    public static void main(String[] args) {
        SpringApplication.run(RaizesDoNordesteApplication.class, args);
    }
}
