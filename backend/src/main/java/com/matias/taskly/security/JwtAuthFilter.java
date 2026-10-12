package com.matias.taskly.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(
            JwtService jwtService,
            UserDetailsService userDetailsService
    ) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    /**
     * Restores Spring Security authentication from the JWT
     * received in each protected HTTP request.
     *
     * The JWT proves who the client is, but Spring authorization
     * works with Authentication inside SecurityContext, so this
     * filter bridges those two representations.
     */
    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {

        String authHeader =
                request.getHeader(HttpHeaders.AUTHORIZATION);

        // Requests without a Bearer JWT continue normally.
        // Spring Security will later decide whether the endpoint
        // requires authentication.
        if (authHeader == null ||
                !authHeader.startsWith("Bearer ")) {

            filterChain.doFilter(request, response);
            return;
        }

        String token =
                authHeader.substring(7);

        // An invalid/expired JWT must never create an Authentication.
        if (!jwtService.isTokenValid(token)) {
            filterChain.doFilter(request, response);
            return;
        }

        String email =
                jwtService.extractEmail(token);

        /*
         * Avoid replacing an Authentication that another security
         * mechanism may already have established for this request.
         */

        if (email !=   null &&
                SecurityContextHolder
                        .getContext()
                        .getAuthentication() == null) {

            /*
             * Reload the user so Spring receives the current
             * authorities and a SecurityUser as principal.
             */
            UserDetails userDetails =
                    userDetailsService
                            .loadUserByUsername(email);

            /*
             * At this point the JWT has already been validated,
             * so we create an authenticated Authentication object.
             */
            UsernamePasswordAuthenticationToken authentication =
                    UsernamePasswordAuthenticationToken.authenticated(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            authentication.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            /*
             * SecurityContext is where Spring Security looks for
             * the authenticated identity during the current request.
             */
            SecurityContext context =
                    SecurityContextHolder.createEmptyContext();

            context.setAuthentication(authentication);

            SecurityContextHolder.setContext(context);
        }

        // Always continue the filter chain after processing the JWT.
        filterChain.doFilter(request, response);
    }
}