package ru.skypro.homework.service;

import ru.skypro.homework.dto.Register;

/**
 * Сервис аутентификации и регистрации пользователей.
 */
public interface AuthService {

    /**
     * Проверяет учётные данные пользователя для входа в систему.
     *
     * @param userName логин (email) пользователя
     * @param password пароль в открытом виде
     * @return {@code true}, если логин и пароль верны
     */
    boolean login(String userName, String password);

    /**
     * Регистрирует нового пользователя в системе.
     *
     * @param register данные регистрации нового пользователя
     * @return {@code true}, если пользователь успешно создан, и {@code false}, если логин уже занят
     */
    boolean register(Register register);
}
