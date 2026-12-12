package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;

// Сервис для сохранения, загрузки и удаления файлов изображений
public interface ImageService {

    String saveImage(MultipartFile image);

    byte[] loadImage(String fileName);

    void deleteImage(String imageUrl);
}
