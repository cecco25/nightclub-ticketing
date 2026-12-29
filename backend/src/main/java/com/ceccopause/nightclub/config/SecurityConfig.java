package com.ceccopause.nightclub.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.UrlHandlerFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final UserDetailsService userDetailsService;
    private final JwtFilter jwtFilter;

    public SecurityConfig(UserDetailsService userDetailsService, JwtFilter jwtFilter) {
        this.userDetailsService = userDetailsService;
        this.jwtFilter = jwtFilter;
    }

    // This filter is used to handle trailing slashes in URLs, ensuring that
    // requests to endpoints with or without a trailing slash are treated the same.
    @Bean
    UrlHandlerFilter urlHandlerFilter() {
        return UrlHandlerFilter
                .trailingSlashHandler("/api/**").wrapRequest()
                .build();
    }

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http.csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(request -> request
                        .requestMatchers(HttpMethod.GET,
                                "/api/events", "/api/events/**",
                                "/api/tickets").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/users/login", "/api/users/register",
                                "/api/stripe/webhook").permitAll()
                        .requestMatchers(HttpMethod.POST,
                                "/api/events", "/api/tickets", "/api/ticket-types").hasAuthority("ADMIN")
                        .requestMatchers("/api/users", "/api/users/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.POST,
                                "/api/purchases", "/api/purchases/validate",
                                "/api/purchases/*/validate").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/purchases/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/events/**", "/api/tickets/**", "/api/ticket-types/**").hasAuthority("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/events/**", "/api/tickets/**", "/api/ticket-types/**").hasAuthority("ADMIN")
                        .anyRequest().authenticated())
                // Set the status directly: sendError() would dispatch to /error, which is
                // itself protected, and turn every 403 into a 401.
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED))
                        .accessDeniedHandler((request, response, ex) -> response
                                .setStatus(HttpStatus.FORBIDDEN.value())))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .addFilterBefore(jwtFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    AuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider provider = new DaoAuthenticationProvider(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder());

        return provider;
    }

    @Bean
    AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }
}
