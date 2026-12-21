package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.NewPassword;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.InvalidPasswordException;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.UserMapper;
import ru.skypro.homework.repository.UserRepository;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

/**
 * Реализация сервиса управления профилем, паролем и аватаром пользователя.
 */
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final ImageService imageService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void setPassword(String email, NewPassword newPassword) {
        UserEntity user = findUserEntityByEmail(email);
        if (!passwordEncoder.matches(newPassword.getCurrentPassword(), user.getPassword())) {
            throw new InvalidPasswordException("Текущий пароль указан неверно");
        }
        user.setPassword(passwordEncoder.encode(newPassword.getNewPassword()));
        userRepository.save(user);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public User getUser(String email) {
        return userMapper.toDto(findUserEntityByEmail(email));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public UpdateUser updateUser(String email, UpdateUser updateUser) {
        UserEntity user = findUserEntityByEmail(email);
        userMapper.updateEntityFromDto(updateUser, user);
        UserEntity saved = userRepository.save(user);
        return userMapper.toUpdateUserDto(saved);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void updateUserImage(String email, MultipartFile image) {
        UserEntity user = findUserEntityByEmail(email);
        String oldImage = user.getImage();
        String newImageUrl = imageService.saveImage(image);
        user.setImage(newImageUrl);
        userRepository.save(user);
        imageService.deleteImage(oldImage);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public UserEntity findUserEntityByEmail(String email) {
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Пользователь не найден: " + email));
    }
}
