package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.CommentMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.security.SecurityAccessHelper;
import ru.skypro.homework.service.CommentService;
import ru.skypro.homework.service.UserService;

/**
 * Реализация сервиса управления комментариями с проверкой прав автора и роли администратора.
 */
@Service
@RequiredArgsConstructor
public class CommentServiceImpl implements CommentService {

    private final CommentRepository commentRepository;
    private final AdRepository adRepository;
    private final CommentMapper commentMapper;
    private final UserService userService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Comments getComments(Integer adId) {
        if (!adRepository.existsById(adId)) {
            throw new ResourceNotFoundException("Объявление не найдено: " + adId);
        }
        return commentMapper.toCommentsDto(commentRepository.findAllByAdId(adId));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Comment addComment(Integer adId, CreateOrUpdateComment dto, String userEmail) {
        AdEntity ad = adRepository.findById(adId)
                .orElseThrow(() -> new ResourceNotFoundException("Объявление не найдено: " + adId));
        UserEntity author = userService.findUserEntityByEmail(userEmail);

        CommentEntity entity = commentMapper.toEntity(dto);
        entity.setAd(ad);
        entity.setAuthor(author);
        entity.setCreatedAt(System.currentTimeMillis());
        return commentMapper.toDto(commentRepository.save(entity));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void deleteComment(Integer adId, Integer commentId, Authentication authentication) {
        CommentEntity comment = findCommentForModification(adId, commentId, authentication);
        commentRepository.delete(comment);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Comment updateComment(Integer adId, Integer commentId, CreateOrUpdateComment dto, Authentication authentication) {
        CommentEntity comment = findCommentForModification(adId, commentId, authentication);
        commentMapper.updateEntityFromDto(dto, comment);
        return commentMapper.toDto(commentRepository.save(comment));
    }

    private CommentEntity findCommentForModification(Integer adId, Integer commentId, Authentication authentication) {
        CommentEntity comment = commentRepository.findByIdAndAdId(commentId, adId)
                .orElseThrow(() -> new ResourceNotFoundException("Комментарий не найден: " + commentId));
        UserEntity currentUser = userService.findUserEntityByEmail(authentication.getName());
        SecurityAccessHelper.verifyAuthorOrAdmin(comment.getAuthor(), currentUser, authentication);
        return comment;
    }
}
