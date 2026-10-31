package com.lumina.config;

import com.lumina.repository.UsuarioRepository;
import com.lumina.security.JwtAuthFilter;
import com.lumina.security.JwtService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import java.util.Arrays;
import java.util.List;

@Configuration
public class SecurityConfig {

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, JwtService jwtService, UsuarioRepository usuarios)
            throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(Customizer.withDefaults())
            .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .exceptionHandling(e -> e.authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                .requestMatchers(HttpMethod.POST, "/api/auth/login").permitAll()
                // o Google redireciona o navegador para cá sem Authorization; o state assinado protege o fluxo
                .requestMatchers(HttpMethod.GET, "/api/google/callback").permitAll()
                // "Minha conta" (dados e troca de senha): qualquer usuário autenticado, inclusive CLIENTE
                .requestMatchers("/api/auth/**").authenticated()
                .requestMatchers("/api/usuarios/**").hasRole("ADMINISTRADORA")
                .requestMatchers("/api/financeiro/**").hasRole("ADMINISTRADORA")
                .requestMatchers(HttpMethod.DELETE, "/api/**").hasRole("ADMINISTRADORA")
                .requestMatchers(HttpMethod.POST, "/api/profissionais/**", "/api/servicos/**", "/api/produtos/**")
                    .hasRole("ADMINISTRADORA")
                .requestMatchers(HttpMethod.PUT, "/api/profissionais/**", "/api/servicos/**", "/api/produtos/**")
                    .hasRole("ADMINISTRADORA")
                // O perfil CLIENTE ainda não tem portal: não pode ler dados internos (clientes, agenda, fichas...)
                .requestMatchers("/api/**").hasAnyRole("ADMINISTRADORA", "PROFISSIONAL")
                .anyRequest().permitAll()
            )
            .addFilterBefore(new JwtAuthFilter(jwtService, usuarios), UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource(
            @Value("${lumina.cors.allowed-origins}") String origens) {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOrigins(Arrays.stream(origens.split(",")).map(String::trim).toList());
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("Authorization", "Content-Type"));
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/api/**", cfg);
        return source;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
