package com.matias.taskly.service;

import com.matias.taskly.config.TaskProperties;
import com.matias.taskly.exceptions.UserNotFoundException;
import com.matias.taskly.model.User;
import com.matias.taskly.repository.UserRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import javax.management.relation.Role;

@Service
public class UserService {



    private final UserRepository userRepository;

    //Tiene la configuracion de cuantas entidades por página se deben devolver en la paginación
    private final TaskProperties taskProperties;


    public UserService(UserRepository userRepository, TaskProperties taskProperties) {
        this.userRepository = userRepository;
        this.taskProperties = taskProperties;
    }



    //Este metodo es usable tanto por user autenticado como por admin
    public User findUserById(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new UserNotFoundException(userId));
    }


    @PreAuthorize("hasRole('ADMIN')")
    public void disableUser(Long userId) {
        // ...
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void assignRole(Long userId, Role role) {
        // ...
    }

    /*
     * Devuelve una página de usuarios.
     * Solo puede ejecutarlo un administrador.
     */
    public Page<User> findAllUsersForAdmin(int page) {

        // Si llega una página negativa, utiliza la primera página.
        int safePage = Math.max(page, 0);

        // Indica qué página buscar y cuántos usuarios debe contener.
        PageRequest pageRequest = PageRequest.of(safePage, taskProperties.getPageSize());

        // Ejecuta la consulta y devuelve los usuarios junto con
        // la información de paginación.
        return userRepository.findAll(pageRequest);
    }





}