package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;

/**
 * Сервис управления профилем, паролем и аватаром текущего пользователя.
 */
public interface UserService {

    /**
     * Обновляет пароль пользователя после проверки текущего пароля.
     *
     * @param email       логин (email) текущего пользователя
     * @param newPassword объект с текущим и новым паролем
     */
    void setPassword(String email, NewPassword newPassword);

    /**
     * Возвращает данные профиля текущего пользователя.
     *
     * @param email логин (email) текущего пользователя
     * @return DTO {@link User} с информацией о пользователе
     */
    User getUser(String email);

    /**
     * Обновляет имя, фамилию и телефон текущего пользователя.
     *
     * @param email      логин (email) текущего пользователя
     * @param updateUser новые контактные данные пользователя
     * @return обновлённое DTO {@link UpdateUser}
     */
    UpdateUser updateUser(String email, UpdateUser updateUser);

    /**
     * Загружает и обновляет аватар текущего пользователя.
     *
     * @param email логин (email) текущего пользователя
     * @param image загружаемый файл изображения
     */
    void updateUserImage(String email, MultipartFile image);

    /**
     * Находит сущность пользователя по его email или выбрасывает исключение, если он не найден.
     *
     * @param email логин (email) пользователя
     * @return сущность {@link UserEntity}
     */
    UserEntity findUserEntityByEmail(String email);
}
