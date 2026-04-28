package com.glowlab.backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.web.filter.CorsFilter;

import java.util.Arrays;
import java.util.Collections;

@Configuration
public class CorsConfig {

    @Bean
    public org.springframework.web.cors.CorsConfigurationSource corsConfigurationSource() {
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        CorsConfiguration config = new CorsConfiguration();
        
        // CHO PHÉP CREDENTIALS
        config.setAllowCredentials(true);
        
        // CHỈ ĐỊNH ĐÍCH DANH PORT CỦA REACT (KHÔNG DÙNG *)
        config.setAllowedOrigins(Collections.singletonList("http://localhost:5173"));
        
        // CÁC HEADER ĐƯỢC PHÉP
        config.setAllowedHeaders(Arrays.asList(
                "Origin", "Content-Type", "Accept", "Authorization",
                "x-requested-with", "Cache-Control"
        ));
        
        // CÁC METHOD ĐƯỢC PHÉP
        config.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH"));

        source.registerCorsConfiguration("/**", config);
        return source;
    }
}