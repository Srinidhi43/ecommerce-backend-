
package com.ecommerce.backend.config;

import com.ecommerce.backend.exception.ErrorResponse;
import tools.jackson.databind.ObjectMapper;

import jakarta.servlet.http.HttpServletResponse;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

        private final JwtAuthenticationFilter jwtAuthenticationFilter;
        private final ObjectMapper objectMapper;

        public SecurityConfig(
                        JwtAuthenticationFilter jwtAuthenticationFilter,
                        ObjectMapper objectMapper) {

                this.jwtAuthenticationFilter = jwtAuthenticationFilter;
                this.objectMapper = objectMapper;
        }

        @Bean
        public PasswordEncoder passwordEncoder() {
                return new BCryptPasswordEncoder();
        }

        @Bean
        public SecurityFilterChain securityFilterChain(HttpSecurity http)
                        throws Exception {

                http
                                .csrf(csrf -> csrf.disable())

                                .sessionManagement(session -> session.sessionCreationPolicy(
                                                SessionCreationPolicy.STATELESS))

                                // Handle authentication and authorization errors
                                .exceptionHandling(exception -> exception

                                                // 401: User is not authenticated
                                                .authenticationEntryPoint((request, response, authException) -> {

                                                        response.setStatus(
                                                                        HttpServletResponse.SC_UNAUTHORIZED);

                                                        response.setContentType(
                                                                        MediaType.APPLICATION_JSON_VALUE);

                                                        ErrorResponse error = new ErrorResponse(
                                                                        401,
                                                                        "Authentication required",
                                                                        null);

                                                        objectMapper.writeValue(
                                                                        response.getOutputStream(),
                                                                        error);
                                                })

                                                // 403: User does not have the required role
                                                .accessDeniedHandler((request, response, accessDeniedException) -> {

                                                        response.setStatus(
                                                                        HttpServletResponse.SC_FORBIDDEN);

                                                        response.setContentType(
                                                                        MediaType.APPLICATION_JSON_VALUE);

                                                        ErrorResponse error = new ErrorResponse(
                                                                        403,
                                                                        "You do not have permission to access this resource",
                                                                        null);

                                                        objectMapper.writeValue(
                                                                        response.getOutputStream(),
                                                                        error);
                                                }))

                                .authorizeHttpRequests(auth -> auth

                                                .requestMatchers("/api/auth/**").permitAll()

                                                .requestMatchers(
                                                                HttpMethod.GET,
                                                                "/api/products/**")
                                                .permitAll()

                                                .requestMatchers("/api/admin/**").hasRole("ADMIN")

                                                .requestMatchers("/api/products/**").denyAll()

                                                .anyRequest().authenticated())

                                .addFilterBefore(
                                                jwtAuthenticationFilter,
                                                UsernamePasswordAuthenticationFilter.class);

                return http.build();
        }
}
