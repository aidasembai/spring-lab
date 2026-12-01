package kz.iitu.springlab.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfiguration {

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/", "/login", "/css/**").permitAll()
                        // LAB12 Sembai Aida IT1-2406-IS: public Task REST API + error page
                        .requestMatchers("/api/tasks/**", "/error").permitAll()
                        // LAB13: catalogue search/rename (Task 1), loan receipts (Task 2), actuator health and caches
                        .requestMatchers("/api/catalogue/**", "/api/loans/**", "/actuator/health", "/actuator/caches").permitAll()
                        // LAB13 Task 4: TEMPORARY permission for the load test - REMOVE BEFORE MERGE
                        .requestMatchers(HttpMethod.GET, "/api/slow").permitAll()
                        .requestMatchers(HttpMethod.GET, "/books/**").hasAnyRole("USER", "ADMIN")
                        .requestMatchers("/books/**").hasRole("ADMIN")
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().denyAll())
                // LAB12/LAB13: JSON APIs without CSRF token
                .csrf(csrf -> csrf.ignoringRequestMatchers("/api/tasks/**", "/api/catalogue/**", "/api/loans/**"))
                .formLogin(form -> form.permitAll())
                .logout(logout -> logout.logoutSuccessUrl("/?logout"))
                .headers(headers -> headers
                        .contentSecurityPolicy(csp -> csp
                                .policyDirectives("default-src 'self'")
                        )
                );
        return http.build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}