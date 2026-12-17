package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.AdEntity;

import java.util.List;

// Репозиторий для работы с таблицей объявлений
public interface AdRepository extends JpaRepository<AdEntity, Integer> {

    // найти все объявления конкретного автора по его id
    List<AdEntity> findAllByAuthorId(Integer authorId);

    // найти все объявления пользователя по его email
    List<AdEntity> findAllByAuthorEmail(String email);
}
