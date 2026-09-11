package com.matias.taskly.security.config;

import com.matias.taskly.repository.UserRepository;
import com.matias.taskly.security.userdetails.SecurityUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;

@Configuration
public class UserManagementConfig {

    /**
     * Defines how Taskly hashes passwords.
     *
     * It is used when creating/changing passwords and by
     * DaoAuthenticationProvider when checking login credentials.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Defines how Spring Security loads a Taskly user by email.
     *
     * Spring needs UserDetails, while our database stores User,
     * so this method also adapts User -> SecurityUser.
     */
    @Bean
    public UserDetailsService userDetailsService(
            UserRepository userRepository
    ) {
        return email -> userRepository
                .findByEmail(email)
                .map(SecurityUser::new)
                .orElseThrow(
                        () -> new UsernameNotFoundException(
                                "User not found with email: " + email
                        )
                );
    }

    /**
     * Provider responsible for username/password authentication.
     *
     * It combines:
     * - UserDetailsService -> loads the user.
     * - PasswordEncoder -> checks the submitted password.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder
    ) {
        DaoAuthenticationProvider provider =
                new DaoAuthenticationProvider();

        provider.setUserDetailsService(userDetailsService);
        provider.setPasswordEncoder(passwordEncoder);

        return provider;
    }

    /**
     * Main entry point used by AuthService to request authentication.
     *
     * ProviderManager delegates the authentication request to
     * the configured AuthenticationProvider.
     */
    @Bean
    public AuthenticationManager authenticationManager(
            DaoAuthenticationProvider authenticationProvider
    ) {
        return new ProviderManager(
                List.of(authenticationProvider)
        );
    }
}