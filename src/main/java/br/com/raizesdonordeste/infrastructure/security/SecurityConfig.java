package br.com.raizesdonordeste.infrastructure.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Configuração central do Spring Security.
 * Define as rotas públicas, protegidas e as regras de autorização por perfil.
 * A API é stateless: sem sessão HTTP, autenticação exclusivamente via JWT.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .headers(h -> h.frameOptions(HeadersConfigurer.FrameOptionsConfig::sameOrigin))
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                // Rotas públicas
                .requestMatchers("/auth/**").permitAll()
                .requestMatchers("/swagger-ui/**", "/api-docs/**", "/swagger-ui.html").permitAll()
                .requestMatchers("/h2-console/**").permitAll()

                // Cardápio público (leitura)
                .requestMatchers(HttpMethod.GET, "/produtos/**").permitAll()
                .requestMatchers(HttpMethod.GET, "/unidades/**").permitAll()

                // Pedidos: cliente, atendente, gerente, admin
                .requestMatchers(HttpMethod.POST, "/pedidos").hasAnyRole("CLIENTE","ATENDENTE","ADMIN","GERENTE")
                .requestMatchers(HttpMethod.GET, "/pedidos/**").hasAnyRole("CLIENTE","ATENDENTE","COZINHA","GERENTE","ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/pedidos/*/status").hasAnyRole("COZINHA","ATENDENTE","GERENTE","ADMIN")
                .requestMatchers(HttpMethod.DELETE, "/pedidos/*").hasAnyRole("CLIENTE","GERENTE","ADMIN")

                // Estoque: apenas gerente e admin
                .requestMatchers("/estoque/**").hasAnyRole("GERENTE","ADMIN")

                // Pagamentos: apenas sistema / admin
                .requestMatchers("/pagamentos/**").hasAnyRole("ADMIN","GERENTE","CLIENTE","ATENDENTE")

                // Fidelidade: cliente e admin
                .requestMatchers("/fidelidade/**").hasAnyRole("CLIENTE","GERENTE","ADMIN")

                // Gestão de usuários: apenas admin
                .requestMatchers("/usuarios/**").hasRole("ADMIN")

                // Qualquer outra rota exige autenticação
                .anyRequest().authenticated()
            )
            .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
