package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.UserEntity;

import java.util.Optional;

// Репозиторий для работы с таблицей пользователей
public interface UserRepository extends JpaRepository<UserEntity, Integer> {

    // поиск пользователя по логину (email)
    Optional<UserEntity> findByEmail(String email);

    // проверка, есть ли уже пользователь с таким email
    boolean existsByEmail(String email);
}
