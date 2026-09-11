package com.matias.taskly.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
public class User {

    public User(
            String nickname,
            String email,
            String password,
            LocalDate dateOfBirth
    ) {
        this.nickname = nickname;
        this.email = email;
        this.password = password;
        this.dateOfBirth = dateOfBirth;
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nombre visible del usuario.
    // No se utiliza como identificador para el login.
    @Column(nullable = false)
    private String nickname;

    // Identificador utilizado para autenticarse.
    @Column(nullable = false, unique = true)
    private String email;

    // Contiene el hash del password, nunca texto plano.
    @Column(nullable = false)
    private String password;

    // Solo necesitamos la fecha, no la hora.
    @Column(name = "date_of_birth")
    private LocalDate dateOfBirth;

    // Se establece automáticamente al persistir el usuario.
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Task> tasks;

    // Guardamos "USER", "ADMIN", etc.
    // SecurityUser será quien lo transforme en "ROLE_USER", "ROLE_ADMIN", etc.
    @Column(nullable = false)
    private String role = "USER";

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }
}