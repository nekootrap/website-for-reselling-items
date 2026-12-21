package ru.skypro.homework.exception;

/**
 * Исключение, выбрасываемое в случае отсутствия запрашиваемой сущности или файла изображения.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
