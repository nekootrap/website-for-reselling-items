package ru.skypro.homework.service;

import org.springframework.security.core.Authentication;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

/**
 * Сервис для просмотра, создания, редактирования и удаления комментариев к объявлениям.
 */
public interface CommentService {

    /**
     * Возвращает все комментарии указанного объявления.
     *
     * @param adId идентификатор объявления
     * @return обёртка {@link Comments} со списком комментариев и их количеством
     */
    Comments getComments(Integer adId);

    /**
     * Добавляет новый комментарий к объявлению.
     *
     * @param adId      идентификатор объявления
     * @param dto       текст комментария
     * @param userEmail логин (email) автора комментария
     * @return созданный комментарий {@link Comment}
     */
    Comment addComment(Integer adId, CreateOrUpdateComment dto, String userEmail);

    /**
     * Удаляет комментарий, если текущий пользователь является его автором или администратором.
     *
     * @param adId           идентификатор объявления
     * @param commentId      идентификатор комментария
     * @param authentication данные аутентификации текущего пользователя
     */
    void deleteComment(Integer adId, Integer commentId, Authentication authentication);

    /**
     * Обновляет текст комментария при наличии прав доступа.
     *
     * @param adId           идентификатор объявления
     * @param commentId      идентификатор комментария
     * @param dto            новый текст комментария
     * @param authentication данные аутентификации текущего пользователя
     * @return обновлённый комментарий {@link Comment}
     */
    Comment updateComment(Integer adId, Integer commentId, CreateOrUpdateComment dto, Authentication authentication);
}
