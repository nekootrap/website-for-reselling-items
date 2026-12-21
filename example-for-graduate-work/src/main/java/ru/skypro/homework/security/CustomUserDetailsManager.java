package ru.skypro.homework.security;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.UserDetailsManager;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.UserRepository;

/**
 * Пользовательская реализация {@link UserDetailsManager} для загрузки, создания,
 * обновления и удаления пользователей в базе данных через {@link UserRepository}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CustomUserDetailsManager implements UserDetailsManager {

    private static final String DEFAULT_FIRST_NAME = "User";
    private static final String DEFAULT_LAST_NAME = "User";
    private static final String DEFAULT_PHONE = "+7(000)000-00-00";

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Загружает пользователя по логину (email) из базы данных.
     *
     * @param username логин (email) пользователя
     * @return данные пользователя {@link UserDetails}
     * @throws UsernameNotFoundException если пользователь не найден
     */
    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserEntity entity = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));
        return new CustomUserDetails(entity);
    }

    /**
     * Создаёт и сохраняет нового пользователя в базе данных.
     *
     * @param user данные нового пользователя
     */
    @Override
    @Transactional
    public void createUser(UserDetails user) {
        if (userExists(user.getUsername())) {
            throw new IllegalArgumentException("Пользователь уже существует: " + user.getUsername());
        }

        UserEntity entity;
        if (user instanceof CustomUserDetails) {
            entity = ((CustomUserDetails) user).getUserEntity();
        } else {
            entity = new UserEntity();
            entity.setEmail(user.getUsername());
            entity.setPassword(user.getPassword());
            entity.setFirstName(DEFAULT_FIRST_NAME);
            entity.setLastName(DEFAULT_LAST_NAME);
            entity.setPhone(DEFAULT_PHONE);
            entity.setRole(extractRole(user));
        }
        userRepository.save(entity);
        log.debug("Создан пользователь в БД: {}", entity.getEmail());
    }

    /**
     * Обновляет данные существующего пользователя в базе данных.
     *
     * @param user обновлённые данные пользователя
     */
    @Override
    @Transactional
    public void updateUser(UserDetails user) {
        UserEntity entity = userRepository.findByEmail(user.getUsername())
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + user.getUsername()));

        if (user instanceof CustomUserDetails) {
            UserEntity updated = ((CustomUserDetails) user).getUserEntity();
            entity.setFirstName(updated.getFirstName());
            entity.setLastName(updated.getLastName());
            entity.setPhone(updated.getPhone());
            entity.setImage(updated.getImage());
            entity.setRole(updated.getRole());
        } else {
            entity.setPassword(user.getPassword());
            entity.setRole(extractRole(user));
        }
        userRepository.save(entity);
    }

    /**
     * Удаляет пользователя по логину (email) при его наличии.
     *
     * @param username логин (email) пользователя
     */
    @Override
    @Transactional
    public void deleteUser(String username) {
        userRepository.findByEmail(username).ifPresent(userRepository::delete);
    }

    /**
     * Изменяет пароль текущего аутентифицированного пользователя после проверки старого пароля.
     *
     * @param oldPassword текущий пароль в открытом виде
     * @param newPassword новый пароль в открытом виде
     */
    @Override
    @Transactional
    public void changePassword(String oldPassword, String newPassword) {
        Authentication currentUser = SecurityContextHolder.getContext().getAuthentication();
        if (currentUser == null) {
            throw new AccessDeniedException("Пользователь не аутентифицирован");
        }
        String username = currentUser.getName();
        UserEntity entity = userRepository.findByEmail(username)
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден: " + username));

        if (!passwordEncoder.matches(oldPassword, entity.getPassword())) {
            throw new BadCredentialsException("Текущий пароль указан неверно");
        }
        entity.setPassword(passwordEncoder.encode(newPassword));
        userRepository.save(entity);
    }

    /**
     * Проверяет, зарегистрирован ли пользователь с указанным логином (email).
     *
     * @param username логин (email) пользователя
     * @return {@code true}, если пользователь существует
     */
    @Override
    @Transactional(readOnly = true)
    public boolean userExists(String username) {
        return userRepository.existsByEmail(username);
    }

    private Role extractRole(UserDetails user) {
        return user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(auth -> auth.startsWith(ApiConstants.ROLE_PREFIX))
                .map(auth -> auth.substring(ApiConstants.ROLE_PREFIX.length()))
                .map(Role::valueOf)
                .findFirst()
                .orElse(Role.USER);
    }
}
