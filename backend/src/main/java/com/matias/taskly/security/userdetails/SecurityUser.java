package com.matias.taskly.security.userdetails;

import com.matias.taskly.model.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

public class SecurityUser implements UserDetails {

    private final User user;

    public SecurityUser(User user) {
        this.user = user;
    }

    /*
     * Para Spring Security, "username" significa el identificador
     * utilizado para autenticar al usuario.
     *
     * En Taskly usamos email para iniciar sesión,
     * por eso devolvemos user.getEmail().
     */
    @Override
    public String getUsername() {
        return user.getEmail();
    }

    /*
     * Devuelve el hash almacenado en la base de datos.
     * DaoAuthenticationProvider lo utilizará junto con
     * PasswordEncoder.matches().
     */
    @Override
    public String getPassword() {
        return user.getPassword();
    }

    /*
     * Nuestro modelo almacena:
     *
     * USER
     * ADMIN
     *
     * Spring Security trabaja habitualmente con:
     *
     * ROLE_USER
     * ROLE_ADMIN
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(
                new SimpleGrantedAuthority(
                        "ROLE_" + user.getRole()
                )
        );
    }

    /*
     * Por ahora Taskly no implementa expiración,
     * bloqueo o deshabilitación de cuentas.
     */
    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

    /*
     * Permite volver desde el principal que maneja Spring Security
     * hacia nuestro objeto de dominio User.
     *
     * Authentication
     *      ↓
     * SecurityUser
     *      ↓
     * User
     */
    public User getUser() {
        return user;
    }
}