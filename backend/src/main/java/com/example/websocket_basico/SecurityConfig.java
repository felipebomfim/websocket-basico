package com.example.websocket_basico;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
public class SecurityConfig {

  @Bean
  SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
    return http
        // para facilitar com front separado (dev), deixa CSRF desabilitado por enquanto
        // depois a gente liga de volta
        .csrf(csrf -> csrf.disable())
        .authorizeHttpRequests(auth -> auth
            .requestMatchers("/", "/index.html", "/assets/**", "/favicon.ico").permitAll()
            .requestMatchers("/ws/**").permitAll() // handshake vai usar sessão/cookie depois do login
            .anyRequest().authenticated()
        )
        .formLogin(Customizer.withDefaults()) // login padrão em /login
        .logout(Customizer.withDefaults())
        .build();
  }

  @Bean
  InMemoryUserDetailsManager users() {
    UserDetails u1 = User.withDefaultPasswordEncoder()
        .username("felipe")
        .password("123")
        .roles("USER")
        .build();

    UserDetails u2 = User.withDefaultPasswordEncoder()
        .username("ana")
        .password("123")
        .roles("USER")
        .build();

    return new InMemoryUserDetailsManager(u1, u2);
  }
}
