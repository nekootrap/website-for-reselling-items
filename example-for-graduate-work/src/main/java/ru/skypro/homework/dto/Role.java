package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;

// Роли пользователей в системе
@Schema(description = "Роль пользователя")
public enum Role {
    USER, ADMIN
}
