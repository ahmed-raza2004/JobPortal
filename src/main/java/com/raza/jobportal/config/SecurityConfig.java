package com.raza.jobportal.config;

import com.raza.jobportal.security.JwtAuthenticationFilter;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    @Autowired
    private JwtAuthenticationFilter jwtFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http)
            throws Exception {

        http
                .csrf(csrf -> csrf.disable())

                .formLogin(form -> form.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS))

                .authorizeHttpRequests(auth -> auth

                        // PUBLIC APIS
                        .requestMatchers(
                                "/api/users/register",
                                "/api/users/login"
                        ).permitAll()

                        // RECRUITER ONLY
                        .requestMatchers(

                                "/api/jobs/create",
                                "/api/jobs/update/**",
                                "/api/jobs/delete/**",
                                "/api/jobs/my-jobs",
                                "/api/jobs/*/applications"

                        ).hasRole("RECRUITER")

                        // USER ONLY
                        .requestMatchers(

                                "/api/applications/apply/**",
                                "/api/applications/my-applications"

                        ).hasRole("USER")
                        // ADMIN ONLY
                        .requestMatchers(

                                "/api/admin/**",
                                "/api/users/**"

                        ).hasRole("ADMIN")

                        // All other api's
                        .anyRequest()
                        .authenticated()
                )

                .addFilterBefore(
                        jwtFilter,
                        UsernamePasswordAuthenticationFilter.class
                );//Before processing authentication, run my JwtAuthenticationFilter {for every request}

        return http.build();
    }
}