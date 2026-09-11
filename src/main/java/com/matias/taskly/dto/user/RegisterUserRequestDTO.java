package com.matias.taskly.dto.user;

import com.fasterxml.jackson.annotation.JsonAlias;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record RegisterUserRequestDTO(

        /*
         * The backend calls this field "nickname".
         *
         * "name" is temporarily accepted because the current React
         * frontend still sends that property during registration.
         */
        @JsonAlias("name")
        @NotBlank
        String nickname,

        @NotBlank
        @Email
        String email,

        @NotBlank
        String password

) {
}