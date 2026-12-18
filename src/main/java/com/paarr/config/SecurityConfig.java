package com.paarr.config;

import java.util.List;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

@Configuration
public class SecurityConfig {

	private final JwtAuthenticationFilter jwtAuthFilter;

	public SecurityConfig(JwtAuthenticationFilter jwtAuthFilter) {
		this.jwtAuthFilter = jwtAuthFilter;
	}


@Bean
public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

    http
        .csrf(csrf -> csrf.disable())
        .cors(cors -> {})
        .authorizeHttpRequests(auth -> auth

            .requestMatchers(HttpMethod.OPTIONS, "/**").permitAll()

            // Authentication APIs
            .requestMatchers("/auth/**").permitAll()

            // Public GET APIs
            .requestMatchers(
                HttpMethod.GET,
                "/api/v1/cms/retail-slides",
                "/api/v1/cms/retail-slides/**",
                "/api/v1/cms/hypermarket-offers",
                "/api/v1/cms/events",
                "/api/v1/hypermarket/departments",
                "/api/v1/hypermarket/categories",
                "/api/v1/hypermarket/categories/**",
                "/api/v1/hypermarket/departments/**"
            ).permitAll()

            // Public leasing enquiry submission
            .requestMatchers(
                HttpMethod.POST,
                "/api/v1/leasing/enquiries",
                "/api/v1/contact/enquiries"
            ).permitAll()

            // ADMIN and MANAGER - CMS management
            .requestMatchers(
                "/api/v1/cms/retail-slides",
                "/api/v1/cms/retail-slides/**",
                "/api/v1/cms/hypermarket-offers",
                "/api/v1/cms/hypermarket-offers/**",
                "/api/v1/cms/events",
                "/api/v1/cms/events/**",
                "/api/v1/hypermarket/categories",
                "/api/v1/hypermarket/categories/**",
                "/api/v1/hypermarket/departments",
                "/api/v1/hypermarket/departments/**"
            ).hasAnyRole("ADMIN", "MANAGER")

            // ADMIN and VENDOR - Media upload
            .requestMatchers("/api/v1/media/upload")
            .hasAnyRole("ADMIN", "VENDOR")

            // ADMIN - Contact enquiry management
            .requestMatchers(
                "/api/v1/admin/contact/enquiries",
                "/api/v1/admin/contact/enquiries/**"
            ).hasRole("ADMIN")

            // ADMIN - Leasing management
            .requestMatchers(
                "/api/v1/admin/leasing/enquiries",
                "/api/v1/admin/leasing/enquiries/**"
            ).hasRole("ADMIN")

            // Existing public APIs
            .requestMatchers(
                "/category/**",
                "/contact/**",
                "/subcategory/**",
                "/store/**",
                "/newsletter/**",
                "/category/home/list",
                "/feedback/**"
            )
            .permitAll()
            .requestMatchers("/error").permitAll()
            .anyRequest().authenticated()
        )

        .sessionManagement(session ->
            session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
        );

    http.addFilterBefore(
        jwtAuthFilter,
        UsernamePasswordAuthenticationFilter.class
    );

    return http.build();
}



@Bean
public CorsConfigurationSource corsConfigurationSource() {

    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(List.of(
    	    "http://localhost:3000",
    	    "https://paarrever.amizhth.com",
    	    "https://www.paarrretail.com",
    	    "https://paarrretail.com"
    	));

    configuration.setAllowedMethods(List.of(
        "GET",
        "POST",
        "PUT",
        "DELETE",
        "PATCH",
        "OPTIONS"
    ));

    configuration.setAllowedHeaders(List.of("*"));

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
        new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}


	@Bean
	public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
		return config.getAuthenticationManager();
	}

	@Bean
	public PasswordEncoder passwordEncoder() {
		return new BCryptPasswordEncoder();
	}
}
