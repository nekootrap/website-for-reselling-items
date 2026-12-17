package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.service.ImageService;

// Контроллер для отдачи загруженных изображений объявлений и аватаров
@Slf4j
@CrossOrigin(value = ApiConstants.FRONTEND_ORIGIN)
@RestController
@RequestMapping("/images")
@RequiredArgsConstructor
@Tag(name = "Изображения")
public class ImageController {

    private final ImageService imageService;

    @Operation(summary = "Получение изображения по имени файла")
    @GetMapping(value = "/{fileName}", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> getImage(@PathVariable String fileName) {
        log.debug("Запрос изображения: {}", fileName);
        return ResponseEntity.ok(imageService.loadImage(fileName));
    }
}
