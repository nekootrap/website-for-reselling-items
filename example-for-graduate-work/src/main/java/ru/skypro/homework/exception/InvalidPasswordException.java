package ru.skypro.homework.exception;

/**
 * Исключение, выбрасываемое при неверном текущем пароле или некорректных данных смены пароля.
 */
public class InvalidPasswordException extends RuntimeException {

    public InvalidPasswordException(String message) {
        super(message);
    }
}
