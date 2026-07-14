package com.matias.taskly.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

/**
 * Filtro que revisa el JWT enviado en el header Authorization.
 *
 * Si el token es válido, registra al usuario como autenticado
 * dentro del SecurityContext de Spring Security.
 */
@Component
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthFilter(JwtService jwtService,
                         UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Obtiene el valor del header Authorization del request
        String authHeader = request.getHeader("Authorization");

        /*
         * Si no existe el header o no contiene un Bearer token,
         * continúa con los demás filtros sin autenticar al usuario.
         */
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            filterChain.doFilter(request, response);
            return;
        }

        // Elimina el prefijo "Bearer " y deja solamente el JWT
        String jwt = authHeader.substring(7);

        /*
         * Verifica que el token tenga una firma válida
         * y que todavía no haya expirado.
         */
        if (!jwtService.isTokenValid(jwt)) {
            filterChain.doFilter(request, response);
            return;
        }

        // Extrae del payload del JWT el email del usuario
        String email = jwtService.extractEmail(jwt);

        /*
         * Solo autentica al usuario si el token contiene un email
         * y todavía no existe una autenticación en el SecurityContext.
         */
        if (email != null
                && SecurityContextHolder.getContext().getAuthentication() == null) {

            /*
             * Busca al usuario en la base de datos usando su email
             * y devuelve la representación que entiende Spring Security.
             */
            UserDetails userDetails =
                    userDetailsService.loadUserByUsername(email);

            /*
             * Crea el objeto Authentication que representa
             * al usuario autenticado dentro de Spring Security.
             *
             * principal: datos del usuario
             * credentials: null porque el JWT ya fue validado
             * authorities: roles y permisos del usuario
             */
            UsernamePasswordAuthenticationToken authToken =
                    new UsernamePasswordAuthenticationToken(
                            userDetails,
                            null,
                            userDetails.getAuthorities()
                    );

            /*
             * Agrega información adicional del request,
             * como la dirección IP y los datos de la sesión.
             */
            authToken.setDetails(
                    new WebAuthenticationDetailsSource()
                            .buildDetails(request)
            );

            /*
             * Guarda la autenticación en el SecurityContext.
             * Desde este punto, Spring Security considera
             * que el usuario está autenticado.
             */
            SecurityContextHolder.getContext()
                    .setAuthentication(authToken);
        }

        // Continúa con los demás filtros y finalmente con el controller
        filterChain.doFilter(request, response);
    }
}