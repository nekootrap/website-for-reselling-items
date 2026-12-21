package ru.skypro.homework.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.Size;

/**
 * DTO с данными для создания нового или редактирования существующего объявления.
 */
@Data
@Schema(description = "Данные для создания или обновления объявления")
public class CreateOrUpdateAd {

    // заголовок объявления
    @Size(min = 4, max = 32)
    @Schema(description = "заголовок объявления", minLength = 4, maxLength = 32)
    private String title;

    // цена товара
    @Min(0)
    @Max(10000000)
    @Schema(description = "цена объявления", minimum = "0", maximum = "10000000")
    private Integer price;

    // описание объявления
    @Size(min = 8, max = 64)
    @Schema(description = "описание объявления", minLength = 8, maxLength = 64)
    private String description;
}
