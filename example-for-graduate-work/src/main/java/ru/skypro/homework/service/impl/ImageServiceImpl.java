package ru.skypro.homework.service.impl;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.service.ImageService;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Map;
import java.util.UUID;

/**
 * Реализация сервиса хранения изображений в локальной файловой системе.
 */
@Slf4j
@Service
public class ImageServiceImpl implements ImageService {

    private static final int MAX_EXTENSION_LENGTH = 10;
    private static final Map<String, String> CONTENT_TYPE_EXTENSIONS = Map.of(
            MediaType.IMAGE_PNG_VALUE, ".png",
            MediaType.IMAGE_JPEG_VALUE, ".jpg",
            MediaType.IMAGE_GIF_VALUE, ".gif",
            "image/webp", ".webp"
    );

    private final Path imagesRoot;

    /**
     * Создаёт сервис хранения изображений с заданной корневой директорией.
     *
     * @param imagesDir путь к директории для сохранения изображений
     */
    public ImageServiceImpl(@Value("${app.images.dir:images}") String imagesDir) {
        this.imagesRoot = Paths.get(imagesDir).toAbsolutePath().normalize();
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public String saveImage(MultipartFile image) {
        if (image == null || image.isEmpty()) {
            throw new IllegalArgumentException("Файл изображения не может быть пустым");
        }
        try {
            Files.createDirectories(imagesRoot);
            String extension = extractExtension(image.getOriginalFilename(), image.getContentType());
            String fileName = UUID.randomUUID() + extension;
            Path targetPath = resolveSafePath(fileName);
            Files.write(targetPath, image.getBytes());
            log.debug("Сохранено изображение: {}", targetPath);
            return ApiConstants.IMAGES_URL_PREFIX + fileName;
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось сохранить изображение", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public byte[] loadImage(String fileName) {
        Path targetPath = resolveSafePath(fileName);
        if (!Files.exists(targetPath) || Files.isDirectory(targetPath)) {
            throw new ResourceNotFoundException("Изображение не найдено: " + fileName);
        }
        try {
            return Files.readAllBytes(targetPath);
        } catch (IOException e) {
            throw new UncheckedIOException("Не удалось прочитать изображение", e);
        }
    }

    /**
     * {@inheritDoc}
     */
    @Override
    public void deleteImage(String imageUrl) {
        if (!StringUtils.hasText(imageUrl) || !imageUrl.startsWith(ApiConstants.IMAGES_URL_PREFIX)) {
            return;
        }
        String fileName = imageUrl.substring(ApiConstants.IMAGES_URL_PREFIX.length());
        try {
            Path targetPath = resolveSafePath(fileName);
            Files.deleteIfExists(targetPath);
        } catch (IOException | IllegalArgumentException e) {
            log.warn("Не удалось удалить старое изображение {}: {}", imageUrl, e.getMessage());
        }
    }

    private Path resolveSafePath(String fileName) {
        if (!StringUtils.hasText(fileName)) {
            throw new IllegalArgumentException("Имя файла не должно быть пустым");
        }
        Path resolved = imagesRoot.resolve(fileName).normalize();
        if (!resolved.startsWith(imagesRoot)) {
            throw new IllegalArgumentException("Недопустимый путь к файлу изображения");
        }
        return resolved;
    }

    private String extractExtension(String originalFilename, String contentType) {
        if (StringUtils.hasText(originalFilename)) {
            int dotIndex = originalFilename.lastIndexOf('.');
            if (dotIndex >= 0) {
                String ext = originalFilename.substring(dotIndex).replaceAll("[^a-zA-Z0-9.]", "");
                if (ext.length() <= MAX_EXTENSION_LENGTH) {
                    return ext;
                }
            }
        }
        if (StringUtils.hasText(contentType)) {
            return CONTENT_TYPE_EXTENSIONS.getOrDefault(contentType, "");
        }
        return "";
    }
}
