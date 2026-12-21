package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * DTO с данными для регистрации нового пользователя.
 */
@Data
@Schema(description = "Данные для регистрации пользователя")
public class Register {

    // логин (используем email)
    @Size(min = 4, max = 32)
    @Schema(description = "логин", minLength = 4, maxLength = 32)
    private String username;

    // пароль
    @Size(min = 8, max = 16)
    @Schema(description = "пароль", minLength = 8, maxLength = 16)
    private String password;

    // имя пользователя
    @Size(min = 2, max = 16)
    @Schema(description = "имя пользователя", minLength = 2, maxLength = 16)
    private String firstName;

    // фамилия пользователя
    @Size(min = 2, max = 16)
    @Schema(description = "фамилия пользователя", minLength = 2, maxLength = 16)
    private String lastName;

    // номер телефона в формате +7 (...)
    @Pattern(regexp = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    @Schema(description = "телефон пользователя", pattern = "\\+7\\s?\\(?\\d{3}\\)?\\s?\\d{3}-?\\d{2}-?\\d{2}")
    private String phone;

    // роль пользователя (USER или ADMIN)
    @Schema(description = "роль пользователя")
    private Role role;
}
