package ca.hccis.scuba.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Security configuration.  Only the secure REST service needs a token, everything
 * else (web pages, reports, the other REST services, Swagger and GraphQL) is open
 * so the earlier sprints keep working.
 *
 * The token is checked using the Google public keys set in application.properties
 * (spring.security.oauth2.resourceserver.jwt.jwk-set-uri).
 *
 * @author Jonathan Dumaguing
 * @since 20261204
 */
@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/secure/**").authenticated()
                        .anyRequest().permitAll())

                //The REST services and GraphQL are called by Postman and the client app which do
                //not have a csrf token.  The web forms still use csrf (Thymeleaf adds the token).
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/**", "/graphql"))

                //Check the Bearer token (JWT) sent to the secure service.
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));

        return http.build();
    }
}
