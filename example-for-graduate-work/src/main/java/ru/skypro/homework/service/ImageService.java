package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Сервис для сохранения, загрузки и удаления файлов изображений на сервере.
 */
public interface ImageService {

    /**
     * Сохраняет загруженный файл изображения и возвращает относительный URL от корня.
     *
     * @param image загружаемый файл изображения
     * @return относительный путь URL вида {@code /images/<uuid>.<ext>}
     */
    String saveImage(MultipartFile image);

    /**
     * Загружает байты изображения по имени файла.
     *
     * @param fileName имя файла изображения
     * @return массив байтов изображения
     */
    byte[] loadImage(String fileName);

    /**
     * Удаляет ранее сохранённый файл изображения по его URL, если файл существует.
     *
     * @param imageUrl относительный URL изображения
     */
    void deleteImage(String imageUrl);
}
