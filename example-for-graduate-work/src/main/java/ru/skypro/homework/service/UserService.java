package ru.skypro.homework.service;

import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;

// Сервис управления профилем и паролем текущего пользователя
public interface UserService {

    void setPassword(String email, NewPassword newPassword);

    User getUser(String email);

    UpdateUser updateUser(String email, UpdateUser updateUser);

    void updateUserImage(String email, MultipartFile image);

    UserEntity findUserEntityByEmail(String email);
}
