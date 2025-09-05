package com.pontoautopecas.utils;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.*;

@Configuration
public class CorsConfig implements WebMvcConfigurer {
  @Override
  public void addCorsMappings(CorsRegistry registry) {
    registry.addMapping("/**") // <<< não use /api/** aqui
        .allowedOrigins(
            "http://localhost:5173", // Vite
            "http://127.0.0.1:5173", // (caso acesse por 127.0.0.1)
            "http://192.168.*:*"
        )
        .allowedMethods("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS")
        .allowedHeaders("*")
        .exposedHeaders("Authorization")
        .allowCredentials(true)
        .maxAge(3600);
  }
}