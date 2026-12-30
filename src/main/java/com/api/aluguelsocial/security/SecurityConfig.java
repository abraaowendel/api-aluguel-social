package com.api.aluguelsocial.security;

import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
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
import org.springframework.security.web.header.writers.ReferrerPolicyHeaderWriter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.net.URI;
import java.time.Duration;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private static final String CSP = "default-src 'self'; img-src 'self' data:; "
            + "style-src 'self' 'unsafe-inline'; script-src 'self'; object-src 'none'; "
            + "frame-ancestors 'none'; base-uri 'self'; form-action 'self'";
    private static final List<String> METODOS_PADRAO =
            List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS");
    private static final List<String> CABECALHOS_PADRAO =
            List.of("Authorization", "Content-Type", "Accept");
    private static final List<String> CABECALHOS_EXPOSTOS_PADRAO = List.of("Content-Disposition");

    private final JsonAuthenticationEntryPoint authenticationEntryPoint;
    private final JsonAccessDeniedHandler accessDeniedHandler;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final CorsProperties corsProperties;

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(Customizer.withDefaults())
                .formLogin(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(exception -> exception
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp.policyDirectives(CSP))
                        .referrerPolicy(referrer -> referrer.policy(
                                ReferrerPolicyHeaderWriter.ReferrerPolicy.STRICT_ORIGIN_WHEN_CROSS_ORIGIN))
                        .httpStrictTransportSecurity(hsts -> hsts
                                .includeSubDomains(true)
                                .maxAgeInSeconds(31_536_000))
                        .frameOptions(HeadersConfigurer.FrameOptionsConfig::deny)
                        .contentTypeOptions(Customizer.withDefaults())
                        .cacheControl(Customizer.withDefaults()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/login", "/auth/refresh", "/auth/logout").permitAll()
                        .requestMatchers("/", "/index.html", "/favicon.ico", "/assets/**", "/error").permitAll()
                        .requestMatchers(HttpMethod.GET,
                                "/{path:^(?!api|auth)[^\\.]*}",
                                "/{path:^(?!api|auth)[^\\.]*}/**").permitAll()
                        .requestMatchers("/api/usuarios/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.GET, "/api/**").hasAnyRole("ADMIN", "VISUALIZADOR")
                        .requestMatchers("/api/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        List<String> origens = corsProperties.allowedOrigins() == null
                ? List.of()
                : corsProperties.allowedOrigins().stream()
                        .filter(origem -> origem != null && !origem.isBlank())
                        .map(String::trim)
                        .toList();

        for (String origem : origens) {
            if ("*".equals(origem)) {
                throw new IllegalStateException("CORS_ALLOWED_ORIGINS não pode conter '*'.");
            }
            validarOrigem(origem);
        }

        CorsConfiguration configuracao = new CorsConfiguration();
        configuracao.setAllowedOrigins(origens);
        configuracao.setAllowedMethods(listaOuPadrao(corsProperties.allowedMethods(), METODOS_PADRAO));
        configuracao.setAllowedHeaders(listaOuPadrao(corsProperties.allowedHeaders(), CABECALHOS_PADRAO));
        configuracao.setExposedHeaders(listaOuPadrao(corsProperties.exposedHeaders(), CABECALHOS_EXPOSTOS_PADRAO));
        // A autenticação usa Bearer token no header Authorization, não cookies de sessão.
        configuracao.setAllowCredentials(false);
        Duration maxAge = corsProperties.maxAge() != null && !corsProperties.maxAge().isNegative()
                ? corsProperties.maxAge() : Duration.ofHours(1);
        configuracao.setMaxAge(maxAge.toSeconds());

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuracao);
        return source;
    }

    private static void validarOrigem(String origem) {
        try {
            URI uri = URI.create(origem);
            String scheme = uri.getScheme();
            boolean schemeValido = scheme != null
                    && (scheme.equalsIgnoreCase("http") || scheme.equalsIgnoreCase("https"));
            boolean semComponentesExtras = uri.getUserInfo() == null
                    && uri.getQuery() == null
                    && uri.getFragment() == null
                    && (uri.getPath() == null || uri.getPath().isEmpty());
            if (!schemeValido || uri.getHost() == null || !semComponentesExtras) {
                throw new IllegalArgumentException();
            }
        } catch (IllegalArgumentException ex) {
            throw new IllegalStateException("Origem CORS inválida em CORS_ALLOWED_ORIGINS: " + origem);
        }
    }

    private static List<String> listaOuPadrao(List<String> valores, List<String> padrao) {
        if (valores == null) {
            return padrao;
        }
        List<String> filtrados = valores.stream()
                .filter(valor -> valor != null && !valor.isBlank())
                .map(String::trim)
                .toList();
        return filtrados.isEmpty() ? padrao : filtrados;
    }
}