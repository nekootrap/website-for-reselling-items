package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.security.CustomUserDetails;
import ru.skypro.homework.service.AuthService;

/**
 * Реализация сервиса авторизации и регистрации пользователей в базе данных.
 */
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserDetailsManager manager;
    private final PasswordEncoder encoder;
    private final UserMapper userMapper;

    /**
     * Проверяет наличие пользователя в БД и совпадение пароля через {@link PasswordEncoder}.
     *
     * @param userName логин (email) пользователя
     * @param password пароль в открытом виде
     * @return {@code true}, если пользователь найден и пароль совпадает
     */
    @Override
    public boolean login(String userName, String password) {
        if (!manager.userExists(userName)) {
            return false;
        }
        UserDetails userDetails = manager.loadUserByUsername(userName);
        return encoder.matches(password, userDetails.getPassword());
    }

    /**
     * Создаёт нового пользователя в БД с шифрованием пароля и ролью по умолчанию {@link Role#USER}.
     *
     * @param register данные регистрации пользователя
     * @return {@code true}, если пользователь успешно зарегистрирован, и {@code false}, если логин уже занят
     */
    @Override
    public boolean register(Register register) {
        if (manager.userExists(register.getUsername())) {
            return false;
        }
        UserEntity entity = userMapper.toEntity(register);
        entity.setPassword(encoder.encode(register.getPassword()));
        if (entity.getRole() == null) {
            entity.setRole(Role.USER);
        }
        manager.createUser(new CustomUserDetails(entity));
        return true;
    }
}
