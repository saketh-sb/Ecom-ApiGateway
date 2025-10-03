package com.example.demo;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.core.userdetails.MapReactiveUserDetailsService;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public MapReactiveUserDetailsService userDetailsService(PasswordEncoder encoder) {
        
        UserDetails admin = User.builder()
                .username("admin")
                .password(encoder.encode("admin123"))
                .roles("ADMIN")
                .build();

       
        UserDetails user = User.builder()
                .username("user")
                .password(encoder.encode("user123"))
                .roles("USER")
                .build();

        return new MapReactiveUserDetailsService(admin, user);
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        http
            .csrf(csrf -> csrf.disable()) 
            .authorizeExchange(exchanges -> exchanges
                .pathMatchers("/actuator/**").permitAll()
                .pathMatchers("/fallback/**").permitAll()
                .pathMatchers(HttpMethod.GET, "/product-service/products/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.POST, "/product-service/products/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.PUT, "/product-service/products/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/product-service/products/**").hasRole("ADMIN")
                
                .pathMatchers(HttpMethod.GET, "/customer-service/customers/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.POST, "/customer-service/customers").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.PUT, "/customer-service/customers/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/customer-service/customers/**").hasRole("ADMIN")
                
                .pathMatchers(HttpMethod.GET, "/customer-service/customers/*/cart/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.POST, "/customer-service/customers/*/cart/**").hasAnyRole("USER", "ADMIN")
                
                .pathMatchers(HttpMethod.GET, "/order-service/orders/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.POST, "/order-service/orders").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.POST, "/order-service/orders/place/**").hasAnyRole("USER", "ADMIN")
                .pathMatchers(HttpMethod.PUT, "/order-service/orders/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/order-service/orders/**").hasRole("ADMIN")
                .pathMatchers(HttpMethod.DELETE, "/order-service/orders/cancel/**").hasAnyRole("USER", "ADMIN")
                
                .anyExchange().authenticated()
            )
            .httpBasic(Customizer.withDefaults()); 

        return http.build();
    }
}