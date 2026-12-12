package ru.skypro.homework.exception;

// Исключение, когда запрашиваемый ресурс не найден в БД
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
