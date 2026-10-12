package com.matias.taskly.mapper;

import com.matias.taskly.dto.user.RegisterUserRequestDTO;
import com.matias.taskly.dto.user.UserResponseDTO;
import com.matias.taskly.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    /**
     * Converts registration HTTP data into a User entity.
     *
     * Database-generated or application-controlled fields are ignored
     * so the client cannot decide values such as id, role or createdAt.
     */
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "tasks", ignore = true)
    @Mapping(target = "dateOfBirth", ignore = true)
    @Mapping(target = "role", ignore = true)
    User toEntity(RegisterUserRequestDTO dto);

    /**
     * Converts the domain User into the representation exposed
     * by normal user endpoints.
     */
    UserResponseDTO toUserResponseDTO(User user);
}