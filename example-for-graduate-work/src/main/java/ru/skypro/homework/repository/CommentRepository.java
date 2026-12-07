package ru.skypro.homework.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import ru.skypro.homework.entity.CommentEntity;

import java.util.List;
import java.util.Optional;

// Репозиторий для работы с таблицей комментариев
public interface CommentRepository extends JpaRepository<CommentEntity, Integer> {

    // получить все комментарии для конкретного объявления
    List<CommentEntity> findAllByAdId(Integer adId);

    // найти конкретный комментарий у конкретного объявления
    Optional<CommentEntity> findByIdAndAdId(Integer id, Integer adId);
}
