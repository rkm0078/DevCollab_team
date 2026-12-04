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
import com.nimbusds.jose.jwk.source.ImmutableSecret;

import java.nio.charset.StandardCharsets;


// Configuration class for setting up security-related beans and configurations, including password encoding, JWT encoding/decoding, and security filter chain.

@Configuration
public class SecurityConfig {

    public static final String ISSUER = "devcollab-api";
    
// Bean for password encoding using BCryptPasswordEncoder. This is used to securely hash user passwords.

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

// Bean for creating a SecretKey for JWT encoding/decoding. The secret key is retrieved from application properties or defaults to a specified value.

    @Bean
    SecretKey jwtSecretKey(@Value("${security.jwt.secret:devcollab-local-secret-key-change-me-32}") String secret) {
        return new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), JWSAlgorithm.HS256.getName());
    }

// Bean for creating a JwtEncoder using the provided SecretKey. This is used to encode JWT tokens.

    @Bean
    JwtEncoder jwtEncoder(SecretKey jwtSecretKey) {
        return new NimbusJwtEncoder(new ImmutableSecret<>(jwtSecretKey.getEncoded()));
    }

// Bean for creating a JwtDecoder using the provided SecretKey. This is used to decode and validate JWT tokens.

    @Bean
    JwtDecoder jwtDecoder(SecretKey jwtSecretKey) {
        NimbusJwtDecoder decoder = NimbusJwtDecoder.withSecretKey(jwtSecretKey)
                .macAlgorithm(MacAlgorithm.HS256)
                .build();
        decoder.setJwtValidator(JwtValidators.createDefaultWithIssuer(ISSUER));
        return decoder;
    }

// Bean for configuring the security filter chain. It disables CSRF protection, allows unauthenticated access to registration and login endpoints, and requires authentication for all other requests. It also configures JWT-based OAuth2 resource server support.

    @Bean
    SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers("/api/auth/register", "/api/auth/login").permitAll()
                        .anyRequest().authenticated())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(jwt -> { }))
                .build();
    }
}
