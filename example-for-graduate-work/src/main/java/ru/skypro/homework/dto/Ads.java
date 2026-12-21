package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Collections;
import java.util.List;

/**
 * DTO-обёртка для списка объявлений и их общего количества.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Список объявлений")
public class Ads {

    // общее количество объявлений
    @Schema(description = "общее количество объявлений")
    private Integer count = 0;

    // список объявлений (по умолчанию пустой, чтобы не возвращать null)
    @Schema(description = "список объявлений")
    private List<Ad> results = Collections.emptyList();
}
