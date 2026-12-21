package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * DTO для краткого отображения карточки объявления в общем списке.
 */
@Data
@Schema(description = "Краткая информация об объявлении")
public class Ad {

    // id автора объявления
    @Schema(description = "id автора объявления")
    private Integer author;

    // ссылка на картинку объявления
    @Schema(description = "ссылка на картинку объявления")
    private String image;

    // id самого объявления
    @Schema(description = "id объявления")
    private Integer pk;

    // цена объявления
    @Schema(description = "цена объявления")
    private Integer price;

    // заголовок объявления
    @Schema(description = "заголовок объявления")
    private String title;
}
