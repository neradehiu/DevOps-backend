package com.atp.fwfe.config;

import com.atp.fwfe.security.JwtFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@EnableMethodSecurity(prePostEnabled = true)
@Configuration
public class SecurityConfig {

    private final JwtFilter jwtFilter;

    public SecurityConfig(JwtFilter jwtFilter) {
        this.jwtFilter = jwtFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // ✅ Cho phép CORS từ frontend
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // ❌ Tắt CSRF
                .csrf(csrf -> csrf.disable())
                // ✅ Cấu hình quyền truy cập
                .authorizeHttpRequests(auth -> auth
                        // Cho phép frontend truy cập file tĩnh
                        .requestMatchers("/", "/index.html", "/favicon.ico", "/static/**").permitAll()
                        // Cho phép WebSocket
                        .requestMatchers("/ws/**").permitAll()
                        // Cho phép API công khai
                        .requestMatchers("/api/auth/**", "/api/chat/**", "/api/companies/**").permitAll()
                        // Cho phép preflight request
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Các request khác cần JWT
                        .anyRequest().authenticated()
                )
                // ✅ Stateless session (JWT)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // ✅ Thêm JwtFilter vào chuỗi filter
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();

        // ✅ Cho phép gọi API từ Flutter Web, Localhost, Render...
        configuration.setAllowedOrigins(List.of(
                "http://localhost",
                "http://localhost:3000",
                "http://localhost:5000",
                "http://localhost:62261", // Flutter Web dev
                "http://165.22.55.126",
                "http://165.22.55.126:80",
                "http://165.22.55.126:8080",
                "https://maf-h4r6.onrender.com"
        ));

        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of("*"));
        configuration.setExposedHeaders(List.of("Authorization"));
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
