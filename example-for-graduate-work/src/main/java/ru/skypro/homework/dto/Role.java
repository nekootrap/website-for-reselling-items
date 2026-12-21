package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;

/**
 * Перечисление ролей пользователей в системе ({@code USER}, {@code ADMIN}).
 */
@Schema(description = "Роль пользователя")
public enum Role {
    USER, ADMIN
}
