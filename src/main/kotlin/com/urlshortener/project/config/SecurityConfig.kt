package com.urlshortener.project.config

import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.security.config.annotation.web.builders.HttpSecurity
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity
import org.springframework.security.web.SecurityFilterChain

@Configuration
@EnableWebSecurity
class SecurityConfig {

    @Bean
    fun securityFilterChain(http: HttpSecurity): SecurityFilterChain {
        http
            .csrf { it.disable() } // Disable CSRF for simplicity in demo
            .authorizeHttpRequests { auth ->
                auth
                    .anyRequest().permitAll() // Allow all requests without authentication
            }
            .formLogin { it.disable() } // Disable form-based login
            .httpBasic { it.disable() } // Disable HTTP basic authentication
        return http.build()
    }
}

