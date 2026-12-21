package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * DTO-обёртка для списка комментариев и их общего количества.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Список комментариев")
public class Comments {

    // общее количество комментариев
    @Schema(description = "общее количество комментариев")
    private Integer count = 0;

    // список комментариев (по умолчанию пустой, чтобы не возвращать null)
    @Schema(description = "список комментариев")
    private List<Comment> results = Collections.emptyList();
}
