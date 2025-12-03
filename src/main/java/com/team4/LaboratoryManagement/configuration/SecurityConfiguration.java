package com.team4.LaboratoryManagement.configuration;

import com.team4.LaboratoryManagement.service.UserDetailServiceCustomizer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import lombok.RequiredArgsConstructor;

/**
 * Spring security configuration for the Laboratory Management application
 * Configures
 * - JWT-based OAuth2 resource server authentication
 * - CORS policy for cross-origin requests
 * - Public endpoints with BCrypt
 */
@Slf4j
@Configuration
@EnableWebSecurity
@RequiredArgsConstructor
public class SecurityConfiguration {

    private static final String[] PUBLIC_ENDPOINTS = {
            "/api/auth/login",
            "/api/auth/refresh",
            "/api/auth/forgot-password",
            "/api/auth/reset-password",
            // Swagger UI
            "/v3/api-docs/**",
            "/swagger-ui/**",
            "/swagger-ui.html",
            "/actuator/health"
    };

    private static final String CORS_MAPPING_PATTERN ="/**";
    private static final String ALLOWED_HEADERS_ALL = "*";
    private static final int BCRYPT_STRENGTH = 12;

    @Value("${cors.allowed-origins}")
    private String[] allowedOrigins;

    private final UserDetailServiceCustomizer userDetailServiceCustomizer;
    private final JwtDecoderConfiguration jwtDecoderConfiguration;

    /**
     * Configures the security filter chain
     * Sets up JWT authentication, CORS, CSRF protection, and authorization rules.
     *
     * @param http the HttpSecurity to configure
     * @return the configured SecurityFilterChain
     * @throws Exception if configuration fails
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        log.info("Configuring security filter chain");
        http
                // SỬA Ở ĐÂY: Chỉ định rõ bean CORS bên dưới
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(PUBLIC_ENDPOINTS).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .jwt(jwtConfigurer -> jwtConfigurer.decoder(jwtDecoderConfiguration )));
        log.info("Security filter chain configured successfully");
        return http.build();
    }

    /**
     * Configures CORS (Cross-Origin Resource Sharing) settings
     * Allows specified origins to access to API with credentials
     * Configurable via application properties: cors.allowed-origins
     * @return configured CorsConfigurationSource
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.asList(allowedOrigins));
        configuration.setAllowedMethods(Arrays.asList(
                "GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"
        ));
        configuration.setAllowedHeaders(List.of(ALLOWED_HEADERS_ALL));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(CORS_MAPPING_PATTERN, configuration);

        log.info("CORS configuration initialized with allowed origins: {}",Arrays.toString(allowedOrigins));
        return source;
    }


    /**
     * Creates the authentication manager with DAO authentication provider
     * Uses custom UserDetailService and Bcrypt password encoder
     * @return configured AuthenticationManager
     */
    @Bean
    public AuthenticationManager authenticationManager() {
        DaoAuthenticationProvider authenticationProvider = new DaoAuthenticationProvider(userDetailServiceCustomizer);
        authenticationProvider.setPasswordEncoder(passwordEncoder());

        log.info("Authentication manager configured with DAO authentication provider");
        return new ProviderManager(authenticationProvider);
    }

    /**
     * Creates BCrypt password encoder for secure password hashing
     * Uses strength of 12 rounds for a good balance between security and performance
     * @return BCryptPasswordEncoder instance
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        log.info("Password encoder configured with BCrypt strength: {}", BCRYPT_STRENGTH);
        return new BCryptPasswordEncoder(BCRYPT_STRENGTH);
    }
}