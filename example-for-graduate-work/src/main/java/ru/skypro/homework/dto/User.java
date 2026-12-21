package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO с информацией о текущем пользователе для личного кабинета.
 */
@Data
@Schema(description = "Информация о пользователе")
public class User {

    // id пользователя
    @Schema(description = "id пользователя")
    private Integer id;

    // логин (email) пользователя
    @Schema(description = "логин пользователя")
    private String email;

    // имя пользователя
    @Schema(description = "имя пользователя")
    private String firstName;

    // фамилия пользователя
    @Schema(description = "фамилия пользователя")
    private String lastName;

    // телефон пользователя
    @Schema(description = "телефон пользователя")
    private String phone;

    // роль пользователя
    @Schema(description = "роль пользователя")
    private Role role;

    // ссылка на аватар пользователя
    @Schema(description = "ссылка на аватар пользователя")
    private String image;
}
