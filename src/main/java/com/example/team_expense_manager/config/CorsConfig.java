package com.example.team_expense_manager.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class CorsConfig {

	@Bean
	public CorsConfigurationSource corsConfigurationSource() {

		CorsConfiguration configuration = new CorsConfiguration();

		// Allow React Vite development server
		configuration.setAllowedOrigins(List.of("http://localhost:5173"));

		// Allow required HTTP methods
		configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));

		// Allow required request headers
		configuration.setAllowedHeaders(List.of("Authorization", "Content-Type", "Accept"));

		// Allow JWT Authorization header
		configuration.setExposedHeaders(List.of("Authorization"));

		// JWT Bearer authentication does not require cookies
		configuration.setAllowCredentials(false);

		UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();

		source.registerCorsConfiguration("/**", configuration);

		return source;
	}
}