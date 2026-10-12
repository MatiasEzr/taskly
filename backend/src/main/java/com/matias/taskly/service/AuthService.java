package com.matias.taskly.service;

import com.matias.taskly.exceptions.ExistEmailException;
import com.matias.taskly.model.User;
import com.matias.taskly.repository.UserRepository;
import com.matias.taskly.security.userdetails.SecurityUser;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
    }

    /**
     * Authenticates an email/password login through Spring Security.
     *
     * AuthService starts the authentication, but it no longer checks
     * the password manually. AuthenticationManager delegates that job
     * to the configured AuthenticationProvider.
     */
    public User loginUser(
            String email,
            String password
    ) {
        Authentication request =
                UsernamePasswordAuthenticationToken
                        .unauthenticated(email, password);

        Authentication result =
                authenticationManager.authenticate(request);

        SecurityUser principal =
                (SecurityUser) result.getPrincipal();

        return principal.getUser();
    }

    /**
     * Creates a local Taskly account.
     *
     * PasswordEncoder is needed here because passwords must be hashed
     * before they are persisted in the database.
     */
    public User registerUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new ExistEmailException(user.getEmail());
        }

        user.setPassword(
                passwordEncoder.encode(user.getPassword())
        );

        return userRepository.save(user);
    }

    /**
     * Finds the local account associated with Google OAuth2
     * or creates one the first time that email logs in.
     *
     * OAuth users receive a random encoded password because they did
     * not choose a local password and authentication is handled by Google.
     */
    public User findOrCreateOAuthUser(
            String email,
            String nickname
    ) {
        return userRepository
                .findByEmail(email)
                .orElseGet(
                        () -> createOAuthUser(
                                email,
                                nickname
                        )
                );
    }

    /**
     * Creates the local User required to represent a new OAuth2 account.
     *
     * This is separated from findOrCreateOAuthUser only to keep the
     * main flow easy to read.
     */
    private User createOAuthUser(
            String email,
            String nickname
    ) {
        User user = new User();

        user.setEmail(email);

        user.setNickname(
                nickname != null && !nickname.isBlank()
                        ? nickname
                        : email
        );

        /*
         * The OAuth user does not know this password.
         * We store a valid BCrypt value instead of an empty password.
         */
        user.setPassword(
                passwordEncoder.encode(
                        UUID.randomUUID().toString()
                )
        );

        return userRepository.save(user);
    }
}