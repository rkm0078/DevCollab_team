package com.devcollab.team.auth;

import com.nimbusds.jose.JWSAlgorithm;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import com.nimbusds.jose.jwk.OctetSequenceKey;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;
import com.nimbusds.jose.proc.SecurityContext;

import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;


// Configuration class for setting up security-related beans and configurations, including password encoding, JWT encoding/decoding, and security filter chain.

@Configuration
public class SecurityConfig {

    public static final String ISSUER = "devcollab-api";
    
// Bean for password encoding using BCryptPasswordEncoder. This is used to securely hash user passwords.

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();  // Use BCrypt for password hashing, which is a strong and adaptive hashing algorithm.
    }

// Bean for creating a SecretKey for JWT encoding/decoding. The secret key is retrieved from application properties or defaults to a specified value.

    @Bean
    SecretKey jwtSecretKey(@Value("${security.jwt.secret:devcollab-local-secret-key-change-me-32}") String secret) {  
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), JWSAlgorithm.HS256.getName());    // Create a SecretKey using the provided secret string, which is used for signing and verifying JWT tokens.
    }

// Bean for creating a JwtEncoder using the provided SecretKey. This is used to encode JWT tokens.

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        OctetSequenceKey signingKey = new OctetSequenceKey.Builder(jwtSecretKey.getEncoded())
                .algorithm(JWSAlgorithm.HS256)
                .build();
        JWKSource<SecurityContext> jwkSource = new ImmutableJWKSet<>(new JWKSet(signingKey));
        return new NimbusJwtEncoder(jwkSource);  // Create a JwtEncoder using the provided HS256 JWK signing key.
    }

// Bean for creating a JwtDecoder using the provided SecretKey. This is used to decode and validate JWT tokens.

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)  // Create a JwtDecoder using the provided SecretKey, which is responsible for decoding and validating JWT tokens.
                .macAlgorithm(MacAlgorithm.HS256)  // Specify the MAC algorithm to be used for decoding JWT tokens, which should match the algorithm used for encoding.
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));  // Set the JWT validator to ensure that the decoded JWT token has the expected issuer, which is important for validating the authenticity of the token.
        return decoder;
    }

// Bean for configuring the security filter chain. It disables CSRF protection, allows unauthenticated access to registration and login endpoints, and requires authentication for all other requests. It also configures JWT-based OAuth2 resource server support.
// The securityFilterChain method configures the security settings for the application, including CSRF protection, CORS settings, authorization rules, and JWT-based OAuth2 resource server support. It returns a SecurityFilterChain that defines how incoming HTTP requests are processed and secured.
    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            CorsConfigurationSource corsConfigurationSource) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)  // Disable CSRF protection for the application
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .authorizeHttpRequests(authorize -> authorize       // Configure authorization rules for HTTP requests
                        .requestMatchers("/api/auth/**", "/api/health").permitAll()
                        .requestMatchers(org.springframework.http.HttpMethod.OPTIONS, "/**").permitAll()
                        .anyRequest().authenticated())  // Require authentication for all other requests
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> { }))  // Enable JWT-based OAuth2 resource server support
                .build(); // Build and return the configured SecurityFilterChain
    }
// Bean for configuring CORS (Cross-Origin Resource Sharing) settings. It allows requests from specified origins and configures allowed methods and headers.
    @Bean
    CorsConfigurationSource corsConfigurationSource(
            @Value("${app.cors.allowed-origins:http://localhost:5173,http://localhost:5174}") String allowedOrigins) {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOrigins(Arrays.stream(allowedOrigins.split(","))
                .map(String::trim)
                .filter(origin -> !origin.isBlank())
                .toList());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        configuration.setAllowCredentials(false);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
