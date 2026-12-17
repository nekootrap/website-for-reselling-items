package ru.skypro.homework.mapper;

import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.Comment;
import ru.skypro.homework.dto.Comments;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.CreateOrUpdateComment;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.dto.Register;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.dto.UpdateUser;
import ru.skypro.homework.dto.User;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;

import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

// Проверяем работу MapStruct-мапперов для всех сущностей и DTO
class MapperTests {

    private final UserMapper userMapper = Mappers.getMapper(UserMapper.class);
    private final AdMapper adMapper = Mappers.getMapper(AdMapper.class);
    private final CommentMapper commentMapper = Mappers.getMapper(CommentMapper.class);

    @Test
    void userMapperShouldMapBothWays() {
        Register register = new Register();
        register.setUsername("user@mail.ru");
        register.setPassword("secret123");
        register.setFirstName("Ivan");
        register.setLastName("Ivanov");
        register.setPhone("+7(999)123-45-67");
        register.setRole(Role.USER);

        UserEntity entity = userMapper.toEntity(register);
        entity.setId(5);
        entity.setImage("/images/avatar.png");

        User userDto = userMapper.toDto(entity);
        assertEquals(5, userDto.getId());
        assertEquals("user@mail.ru", userDto.getEmail());
        assertEquals("Ivan", userDto.getFirstName());
        assertEquals("Ivanov", userDto.getLastName());
        assertEquals("+7(999)123-45-67", userDto.getPhone());
        assertEquals(Role.USER, userDto.getRole());
        assertEquals("/images/avatar.png", userDto.getImage());

        UpdateUser updateUser = new UpdateUser();
        updateUser.setFirstName("Petr");
        updateUser.setLastName("Petrov");
        updateUser.setPhone("+7(999)765-43-21");
        userMapper.updateEntityFromDto(updateUser, entity);

        assertEquals("Petr", entity.getFirstName());
        assertEquals("Petrov", entity.getLastName());
        assertEquals("+7(999)765-43-21", entity.getPhone());
    }

    @Test
    void adMapperShouldMapAdAndExtendedAd() {
        UserEntity author = new UserEntity();
        author.setId(10);
        author.setEmail("seller@mail.ru");
        author.setFirstName("Anna");
        author.setLastName("Smirnova");
        author.setPhone("+7(900)111-22-33");

        CreateOrUpdateAd createDto = new CreateOrUpdateAd();
        createDto.setTitle("Laptop");
        createDto.setPrice(45000);
        createDto.setDescription("Working laptop in good state");

        AdEntity entity = adMapper.toEntity(createDto);
        entity.setId(77);
        entity.setImage("/ads/77/image");
        entity.setAuthor(author);

        Ad adDto = adMapper.toDto(entity);
        assertEquals(77, adDto.getPk());
        assertEquals(10, adDto.getAuthor());
        assertEquals("Laptop", adDto.getTitle());
        assertEquals(45000, adDto.getPrice());
        assertEquals("/ads/77/image", adDto.getImage());

        ExtendedAd extendedAd = adMapper.toExtendedDto(entity);
        assertEquals(77, extendedAd.getPk());
        assertEquals("Anna", extendedAd.getAuthorFirstName());
        assertEquals("Smirnova", extendedAd.getAuthorLastName());
        assertEquals("seller@mail.ru", extendedAd.getEmail());
        assertEquals("+7(900)111-22-33", extendedAd.getPhone());
        assertEquals("Working laptop in good state", extendedAd.getDescription());

        Ads adsDto = adMapper.toAdsDto(List.of(entity));
        assertEquals(1, adsDto.getCount());
        assertEquals(1, adsDto.getResults().size());

        Ads emptyAds = adMapper.toAdsDto(Collections.emptyList());
        assertEquals(0, emptyAds.getCount());
        assertNotNull(emptyAds.getResults());
    }

    @Test
    void commentMapperShouldMapCommentAndComments() {
        UserEntity author = new UserEntity();
        author.setId(3);
        author.setFirstName("Olga");
        author.setImage("/users/3/image");

        CreateOrUpdateComment createDto = new CreateOrUpdateComment();
        createDto.setText("Is price negotiable?");

        CommentEntity entity = commentMapper.toEntity(createDto);
        entity.setId(12);
        entity.setCreatedAt(1700000000000L);
        entity.setAuthor(author);

        Comment commentDto = commentMapper.toDto(entity);
        assertEquals(12, commentDto.getPk());
        assertEquals(3, commentDto.getAuthor());
        assertEquals("Olga", commentDto.getAuthorFirstName());
        assertEquals("/users/3/image", commentDto.getAuthorImage());
        assertEquals(1700000000000L, commentDto.getCreatedAt());
        assertEquals("Is price negotiable?", commentDto.getText());

        Comments commentsDto = commentMapper.toCommentsDto(List.of(entity));
        assertEquals(1, commentsDto.getCount());
        assertEquals(1, commentsDto.getResults().size());
    }
}
