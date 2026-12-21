package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.entity.CommentEntity;

import java.util.Collections;
import java.util.List;

/**
 * MapStruct-маппер для преобразования между сущностью {@link CommentEntity} и DTO комментариев.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface CommentMapper {

    // переводим сущность комментария в DTO с данными автора
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "author", source = "author.id")
    @Mapping(target = "authorImage", source = "author.image")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    Comment toDto(CommentEntity entity);

    // создаем сущность комментария из DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "ad", ignore = true)
    CommentEntity toEntity(CreateOrUpdateComment dto);

    // обновляем текст существующего комментария
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "ad", ignore = true)
    void updateEntityFromDto(CreateOrUpdateComment dto, @MappingTarget CommentEntity entity);

    // переводим список сущностей комментариев в список DTO
    List<Comment> toDtoList(List<CommentEntity> entities);

    // собираем обертку Comments (всегда без null)
    default Comments toCommentsDto(List<CommentEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return new Comments(0, Collections.emptyList());
        }
        List<Comment> results = toDtoList(entities);
        return new Comments(results.size(), results);
    }
}
