package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * DTO с текстом для создания или редактирования комментария.
 */
@Data
@Schema(description = "Текст комментария")
public class CreateOrUpdateComment {

    // текст комментария (обязательное поле)
    @NotBlank
    @Size(min = 8, max = 64)
    @Schema(description = "текст комментария", minLength = 8, maxLength = 64, required = true)
    private String text;
}
