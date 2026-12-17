package ru.skypro.homework.repository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.CommentEntity;
import ru.skypro.homework.entity.UserEntity;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Проверяем работу репозиториев и схему БД после миграций Liquibase
@SpringBootTest
@Transactional
class RepositoryIntegrationTest {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdRepository adRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Test
    void repositoriesShouldSaveAndFindEntities() {
        UserEntity user = new UserEntity();
        user.setEmail("test@skypro.ru");
        user.setPassword("encodedPassword");
        user.setFirstName("Polina");
        user.setLastName("Tikhonova");
        user.setPhone("+7(999)000-11-22");
        user.setRole(Role.USER);
        UserEntity savedUser = userRepository.save(user);

        Optional<UserEntity> foundUser = userRepository.findByEmail("test@skypro.ru");
        assertTrue(foundUser.isPresent());
        assertEquals(savedUser.getId(), foundUser.get().getId());

        AdEntity ad = new AdEntity();
        ad.setTitle("Guitar");
        ad.setPrice(12000);
        ad.setDescription("Acoustic guitar in great condition");
        ad.setAuthor(savedUser);
        AdEntity savedAd = adRepository.save(ad);

        List<AdEntity> userAds = adRepository.findAllByAuthorId(savedUser.getId());
        assertEquals(1, userAds.size());
        assertEquals("Guitar", userAds.get(0).getTitle());

        CommentEntity comment = new CommentEntity();
        comment.setText("Can I pick it up today?");
        comment.setCreatedAt(System.currentTimeMillis());
        comment.setAuthor(savedUser);
        comment.setAd(savedAd);
        CommentEntity savedComment = commentRepository.save(comment);

        List<CommentEntity> adComments = commentRepository.findAllByAdId(savedAd.getId());
        assertEquals(1, adComments.size());
        assertTrue(commentRepository.findByIdAndAdId(savedComment.getId(), savedAd.getId()).isPresent());
    }
}
