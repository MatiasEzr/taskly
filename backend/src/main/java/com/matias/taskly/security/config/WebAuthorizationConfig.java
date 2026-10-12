package com.matias.taskly.security.config;

import com.matias.taskly.security.JwtAuthFilter;
import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class WebAuthorizationConfig {




    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http,
                                           JwtAuthFilter jwtAuthFilter,
                                           OAuth2SuccessHandler oAuth2SuccessHandler,
                                           HttpCookieOAuth2AuthorizationRequestRepository cookieRepo,
                                           CorsConfigurationSource corsConfigurationSource) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource))

                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session -> session
                        .sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/auth/**").permitAll()
                        .requestMatchers("/admin/**").hasRole("ADMIN")
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .authorizationEndpoint(endpoint -> endpoint
                                // En vez de sesión, usá la cookie para guardar el state
                                .authorizationRequestRepository(cookieRepo)
                        )
                        // Después del login exitoso, ejecutá tu handler
                        .successHandler(oAuth2SuccessHandler)
                )
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .build();
    }


    /*
     * Spring Boot normalmente registra automáticamente los beans de tipo Filter
     * como filtros del Servlet Container.
     *
     * Como este JwtAuthFilter queremos agregarlo manualmente a la
     * SecurityFilterChain con addFilterBefore(), deshabilitamos aquí
     * su registro automático como Servlet Filter.
     *
     * El JwtAuthFilter sigue siendo un bean de Spring, por lo que puede
     * recibir dependencias y ser inyectado en la configuración de seguridad.
     *
     * OncePerRequestFilter no sustituye esta configuración: aunque evita
     * determinadas ejecuciones repetidas, necesitamos controlar específicamente
     * dónde se ejecuta el filtro dentro de la SecurityFilterChain.
     */
    @Bean
    public FilterRegistrationBean<JwtAuthFilter> jwtAuthFilterRegistration(
            JwtAuthFilter jwtAuthFilter
    ) {
        FilterRegistrationBean<JwtAuthFilter> registration =
                new FilterRegistrationBean<>(jwtAuthFilter);

        // Evita el registro automático en el Servlet Container.
        registration.setEnabled(false);

        return registration;
    }


}