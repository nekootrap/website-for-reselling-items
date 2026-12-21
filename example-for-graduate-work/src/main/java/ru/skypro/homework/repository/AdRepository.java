package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.AdEntity;

import java.util.List;

/**
 * Spring Data JPA репозиторий для работы с объявлениями ({@link AdEntity}).
 */
public interface AdRepository extends JpaRepository<AdEntity, Integer> {

    // найти все объявления конкретного автора по его id
    List<AdEntity> findAllByAuthorId(Integer authorId);

    // найти все объявления пользователя по его email
    List<AdEntity> findAllByAuthorEmail(String email);
}
