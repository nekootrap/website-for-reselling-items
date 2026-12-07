package ru.skypro.homework.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

import javax.validation.Valid;

// Контроллер для работы с объявлениями
@Slf4j
@CrossOrigin(value = ApiConstants.FRONTEND_ORIGIN)
@RestController
@RequestMapping("/ads")
@Tag(name = "Объявления")
public class AdsController {

    // Получение всех объявлений для главной страницы
    @Operation(summary = "Получение всех объявлений")
    @ApiResponse(
            responseCode = "200",
            description = "OK",
            content = @Content(schema = @Schema(implementation = Ads.class))
    )
    @GetMapping
    public ResponseEntity<Ads> getAllAds() {
        log.debug("Вызван метод получения всех объявлений");
        return ResponseEntity.ok(new Ads());
    }

    // Создание нового объявления с картинкой
    @Operation(summary = "Добавление объявления")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "201",
                    description = "Created",
                    content = @Content(schema = @Schema(implementation = Ad.class))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<Ad> addAd(@Valid @RequestPart("properties") CreateOrUpdateAd properties,
                                    @RequestPart("image") MultipartFile image) {
        log.debug("Вызван метод добавления объявления: {}", properties.getTitle());
        Ad ad = new Ad();
        ad.setPk(ApiConstants.DEFAULT_STUB_ID);
        ad.setTitle(properties.getTitle());
        ad.setPrice(properties.getPrice());
        return ResponseEntity.status(HttpStatus.CREATED).body(ad);
    }

    // Получение полной информации об одном объявлении по его id
    @Operation(summary = "Получение информации об объявлении")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = ExtendedAd.class))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @GetMapping("/{id}")
    public ResponseEntity<ExtendedAd> getAds(@PathVariable Integer id) {
        log.debug("Вызван метод получения объявления с id={}", id);
        ExtendedAd extendedAd = new ExtendedAd();
        extendedAd.setPk(id);
        return ResponseEntity.ok(extendedAd);
    }

    // Удаление объявления по id
    @Operation(summary = "Удаление объявления")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "No Content"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> removeAd(@PathVariable Integer id) {
        log.debug("Вызван метод удаления объявления с id={}", id);
        return ResponseEntity.noContent().build();
    }

    // Обновление заголовка, цены и описания объявления
    @Operation(summary = "Обновление информации об объявлении")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = Ad.class))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @PatchMapping("/{id}")
    public ResponseEntity<Ad> updateAds(@PathVariable Integer id,
                                        @Valid @RequestBody CreateOrUpdateAd properties) {
        log.debug("Вызван метод обновления объявления с id={}", id);
        Ad ad = new Ad();
        ad.setPk(id);
        ad.setTitle(properties.getTitle());
        ad.setPrice(properties.getPrice());
        return ResponseEntity.ok(ad);
    }

    // Получение списка объявлений текущего авторизованного пользователя
    @Operation(summary = "Получение объявлений авторизованного пользователя")
    @ApiResponses({
            @ApiResponse(
                    responseCode = "200",
                    description = "OK",
                    content = @Content(schema = @Schema(implementation = Ads.class))
            ),
            @ApiResponse(responseCode = "401", description = "Unauthorized")
    })
    @GetMapping("/me")
    public ResponseEntity<Ads> getAdsMe() {
        log.debug("Вызван метод получения объявлений текущего пользователя");
        return ResponseEntity.ok(new Ads());
    }

    // Обновление картинки у существующего объявления
    @Operation(summary = "Обновление картинки объявления")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "OK"),
            @ApiResponse(responseCode = "401", description = "Unauthorized"),
            @ApiResponse(responseCode = "403", description = "Forbidden"),
            @ApiResponse(responseCode = "404", description = "Not found")
    })
    @PatchMapping(
            value = "/{id}/image",
            consumes = MediaType.MULTIPART_FORM_DATA_VALUE,
            produces = MediaType.APPLICATION_OCTET_STREAM_VALUE
    )
    public ResponseEntity<byte[]> updateImage(@PathVariable Integer id,
                                              @RequestPart("image") MultipartFile image) {
        log.debug("Вызван метод обновления картинки для объявления id={}, файл: {}", id, image.getOriginalFilename());
        return ResponseEntity.ok(new byte[0]);
    }
}
