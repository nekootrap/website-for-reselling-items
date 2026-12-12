package ru.skypro.homework.service;

import org.springframework.security.core.Authentication;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;

// Сервис управления комментариями к объявлениям
public interface CommentService {

    Comments getComments(Integer adId);

    Comment addComment(Integer adId, CreateOrUpdateComment dto, String userEmail);

    void deleteComment(Integer adId, Integer commentId, Authentication authentication);

    Comment updateComment(Integer adId, Integer commentId, CreateOrUpdateComment dto, Authentication authentication);
}
