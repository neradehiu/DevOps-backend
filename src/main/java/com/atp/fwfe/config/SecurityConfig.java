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
                // ✅ Cho phép CORS từ domain frontend
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                // ❌ Tắt CSRF vì backend là REST API
                .csrf(csrf -> csrf.disable())
                // ✅ Cấu hình phân quyền endpoint
                .authorizeHttpRequests(auth -> auth
                        // Cho phép truy cập các file tĩnh
                        .requestMatchers("/", "/index.html", "/favicon.ico", "/static/**").permitAll()
                        // Cho phép WebSocket
                        .requestMatchers("/ws/**").permitAll()
                        // Cho phép các API public
                        .requestMatchers("/api/auth/**", "/api/chat/**", "/api/companies/**").permitAll()
                        // Cho phép preflight OPTIONS
                        .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()
                        // Các request khác cần đăng nhập
                        .anyRequest().authenticated()
                )
                // ✅ Stateless session (dùng JWT)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // ✅ Thêm JwtFilter vào trước UsernamePasswordAuthenticationFilter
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

        // ✅ Các origin được phép gọi API
        configuration.setAllowedOrigins(List.of(
                "http://165.22.55.126",
                "http://165.22.55.126:80",
                "http://165.22.55.126:8080",
                "http://165.22.55.126:5173", // ví dụ nếu dùng Vite
                "http://localhost",
                "http://localhost:3000",
                "http://localhost:5000"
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
