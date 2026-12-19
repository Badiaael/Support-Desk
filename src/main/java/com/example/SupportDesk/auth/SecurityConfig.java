package com.example.SupportDesk.auth;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    private static final String JSON_401 =
            "{\"code\":\"UNAUTHORIZED\",\"message\":\"Authentification requise\",\"details\":{}}";
    private static final String JSON_403 =
            "{\"code\":\"FORBIDDEN\",\"message\":\"Accès refusé pour votre rôle\",\"details\":{}}";

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration)
            throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .httpBasic(AbstractHttpConfigurer::disable)
            .formLogin(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/health", "/api/auth/login", "/error").permitAll()
                .requestMatchers("/api/auth/me").authenticated()
                .requestMatchers("/api/admin/**").hasRole("ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/clients").hasRole("ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/clients").hasAnyRole("TECHNICIAN", "ADMIN")
                .requestMatchers("/api/reports/**").hasAnyRole("TECHNICIAN", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tickets").hasAnyRole("TECHNICIAN", "ADMIN")
                .requestMatchers(HttpMethod.GET, "/api/tickets", "/api/tickets/**")
                    .hasAnyRole("TECHNICIAN", "CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.PATCH, "/api/tickets/*/status")
                    .hasAnyRole("TECHNICIAN", "CLIENT", "ADMIN")
                .requestMatchers(HttpMethod.POST, "/api/tickets/*/comments")
                    .hasAnyRole("TECHNICIAN", "CLIENT", "ADMIN")
                .anyRequest().denyAll())
            .logout(logout -> logout
                .logoutUrl("/api/auth/logout")
                .logoutSuccessHandler((request, response, authentication) -> response.setStatus(200)))
            .exceptionHandling(handling -> handling
                .authenticationEntryPoint((request, response, ex) -> {
                    response.setStatus(401);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(JSON_401);
                })
                .accessDeniedHandler((request, response, ex) -> {
                    response.setStatus(403);
                    response.setContentType("application/json;charset=UTF-8");
                    response.getWriter().write(JSON_403);
                }));

        return http.build();
    }
}