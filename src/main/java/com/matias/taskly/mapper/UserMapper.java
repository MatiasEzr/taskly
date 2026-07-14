package com.matias.taskly.mapper;

import com.matias.taskly.dto.user.AuthResponseDTO;
import com.matias.taskly.dto.user.RegisterUserRequestDTO;
import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface UserMapper {

    // Cliente manda RegisterUserRequestDTO → convertís a entidad para guardar en la BD
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "nickname", ignore = true)
    @Mapping(target = "dateOfBirth", ignore = true)
    @Mapping(target = "role", ignore = true)
    @Mapping(target = "authorities", ignore = true)
    User toEntity(RegisterUserRequestDTO dto);

    // Entidad User → la convertís a AuthResponseDTO para devolver al cliente
    AuthResponseDTO toAuthResponseDTO(User user);

    // Entidad User → la convertís a UserResponseDTO para devolver al cliente
    UserResponseDTO toUserResponseDTO(User user);

    // Lista de entidades → lista de AuthResponseDTOs
    List<AuthResponseDTO> toAuthResponseDTOList(List<User> users);

    // Lista de entidades → lista de UserResponseDTOs
    List<UserResponseDTO> toUserResponseDTOList(List<User> users);
}