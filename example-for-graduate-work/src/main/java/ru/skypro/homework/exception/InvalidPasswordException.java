package ru.skypro.homework.exception;

// Исключение при неверном текущем пароле или некорректных данных запроса
public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException(String message) {
        super(message);
    }
}
