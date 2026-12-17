package ru.skypro.homework.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.repository.CommentRepository;
import ru.skypro.homework.repository.UserRepository;

import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Интеграционные тесты эндпоинтов, БД-аутентификации, ролей и прав доступа (Этап 3)
@SpringBootTest
@AutoConfigureMockMvc
class ControllerEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private AdRepository adRepository;

    @Autowired
    private CommentRepository commentRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @BeforeEach
    void cleanDatabase() {
        commentRepository.deleteAll();
        adRepository.deleteAll();
        userRepository.deleteAll();
    }

    @Test
    void openApiDocsShouldBeAccessibleWithoutAuth() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/ads']").exists())
                .andExpect(jsonPath("$.paths['/users/me']").exists())
                .andExpect(jsonPath("$.paths['/ads/{id}/comments']").exists());
    }

    @Test
    void getAllAdsShouldReturnOkWithoutAuth() throws Exception {
        mockMvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.results").isArray());
    }

    @Test
    void protectedEndpointsShouldRequireAuthentication() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/ads/me"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/ads/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    @WithMockUser(roles = "GUEST")
    void insufficientRoleShouldReturnForbidden() throws Exception {
        mockMvc.perform(get("/ads/1"))
                .andExpect(status().isForbidden());
    }

    @Test
    void registerLoginAndUserProfileFlowShouldPersistInDatabase() throws Exception {
        registerUser("user@mail.ru", "password123", "Ivan", "Ivanov", "USER");

        // Повторная регистрация с тем же логином запрещена
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRegisterJson("user@mail.ru", "password123", "Ivan", "Ivanov", "USER")))
                .andExpect(status().isBadRequest());

        // Пароль хранится в БД в зашифрованном виде
        UserEntity savedUser = userRepository.findByEmail("user@mail.ru").orElseThrow();
        assertNotEquals("password123", savedUser.getPassword());
        assertTrue(passwordEncoder.matches("password123", savedUser.getPassword()));

        // Логин с верным и неверным паролем
        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user@mail.ru\",\"password\":\"wrongpass\"}"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(post("/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"user@mail.ru\",\"password\":\"password123\"}"))
                .andExpect(status().isOk());

        // Просмотр и обновление профиля
        mockMvc.perform(get("/users/me")
                        .with(httpBasic("user@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("user@mail.ru"))
                .andExpect(jsonPath("$.firstName").value("Ivan"));

        mockMvc.perform(patch("/users/me")
                        .with(httpBasic("user@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Petr\",\"lastName\":\"Petrov\",\"phone\":\"+7(999)765-43-21\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Petr"))
                .andExpect(jsonPath("$.lastName").value("Petrov"));

        // Обновление аватара и получение по URL с корректным Content-Type
        byte[] avatarBytes = new byte[]{10, 20, 30};
        MockMultipartFile avatar = new MockMultipartFile(
                "image", "avatar.png", MediaType.IMAGE_PNG_VALUE, avatarBytes
        );
        mockMvc.perform(multipart("/users/me/image")
                        .file(avatar)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("user@mail.ru", "password123")))
                .andExpect(status().isOk());

        UserEntity updatedUser = userRepository.findByEmail("user@mail.ru").orElseThrow();
        assertTrue(updatedUser.getImage().startsWith("/images/"));
        mockMvc.perform(get(updatedUser.getImage()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_PNG))
                .andExpect(content().bytes(avatarBytes));

        // Повторное обновление аватара заменяет старый файл новым
        byte[] newAvatarBytes = new byte[]{40, 50, 60};
        MockMultipartFile newAvatar = new MockMultipartFile(
                "image", "avatar2.jpg", MediaType.IMAGE_JPEG_VALUE, newAvatarBytes
        );
        mockMvc.perform(multipart("/users/me/image")
                        .file(newAvatar)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("user@mail.ru", "password123")))
                .andExpect(status().isOk());

        UserEntity userWithSecondAvatar = userRepository.findByEmail("user@mail.ru").orElseThrow();
        mockMvc.perform(get(updatedUser.getImage()))
                .andExpect(status().isNotFound());
        mockMvc.perform(get(userWithSecondAvatar.getImage()))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(newAvatarBytes));

        // Смена пароля: неверный старый пароль -> 400
        mockMvc.perform(post("/users/set_password")
                        .with(httpBasic("user@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"wrongpass\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isBadRequest());

        // Смена пароля: верный старый пароль -> 200, новый пароль шифруется и работает для Basic Auth
        mockMvc.perform(post("/users/set_password")
                        .with(httpBasic("user@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"password123\",\"newPassword\":\"newpass123\"}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/users/me")
                        .with(httpBasic("user@mail.ru", "password123")))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/users/me")
                        .with(httpBasic("user@mail.ru", "newpass123")))
                .andExpect(status().isOk());
    }

    @Test
    void adsAndCommentsCrudShouldEnforceOwnershipAndAdminRights() throws Exception {
        registerUser("owner@mail.ru", "password123", "Anna", "Sidorova", "USER");
        registerUser("other@mail.ru", "password123", "Oleg", "Smirnov", "USER");
        registerUser("admin@mail.ru", "password123", "Admin", "Root", "ADMIN");

        // Создание объявления
        MockMultipartFile properties = new MockMultipartFile(
                "properties",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                "{\"title\":\"Bike\",\"price\":5000,\"description\":\"Good condition bike\"}".getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile image = new MockMultipartFile(
                "image", "bike.jpg", MediaType.IMAGE_JPEG_VALUE, new byte[]{1, 2, 3}
        );

        MvcResult createAdResult = mockMvc.perform(multipart("/ads")
                        .file(properties)
                        .file(image)
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Bike"))
                .andExpect(jsonPath("$.price").value(5000))
                .andReturn();

        JsonNode adJson = objectMapper.readTree(createAdResult.getResponse().getContentAsString());
        int adId = adJson.get("pk").asInt();

        // Главная страница доступна без авторизации и показывает созданное объявление
        mockMvc.perform(get("/ads"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.results[0].pk").value(adId));

        // Полная информация об объявлении и объявления текущего пользователя
        mockMvc.perform(get("/ads/" + adId)
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("owner@mail.ru"))
                .andExpect(jsonPath("$.authorFirstName").value("Anna"));

        mockMvc.perform(get("/ads/me")
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1));

        // Чужой пользователь (USER) не может менять или удалять чужое объявление -> 403
        mockMvc.perform(patch("/ads/" + adId)
                        .with(httpBasic("other@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Hacked\",\"price\":1,\"description\":\"Attempt to edit\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/ads/" + adId)
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isForbidden());

        // Владелец может обновить объявление и его картинку
        mockMvc.perform(patch("/ads/" + adId)
                        .with(httpBasic("owner@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New bike\",\"price\":4500,\"description\":\"Updated description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("New bike"));

        MockMultipartFile newImage = new MockMultipartFile(
                "image", "bike2.jpg", MediaType.IMAGE_JPEG_VALUE, new byte[]{4, 5, 6}
        );
        mockMvc.perform(multipart("/ads/" + adId + "/image")
                        .file(newImage)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andExpect(content().bytes(new byte[]{4, 5, 6}));

        // Проверяем, что обновленная картинка объявления отдается по URL из ExtendedAd
        MvcResult adDetailsResult = mockMvc.perform(get("/ads/" + adId)
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andReturn();
        String adImageUrl = objectMapper.readTree(adDetailsResult.getResponse().getContentAsString())
                .get("image").asText();
        assertTrue(adImageUrl.startsWith("/images/"));
        mockMvc.perform(get(adImageUrl))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.IMAGE_JPEG))
                .andExpect(content().bytes(new byte[]{4, 5, 6}));

        // Чужой пользователь не может обновить картинку чужого объявления -> 403
        mockMvc.perform(multipart("/ads/" + adId + "/image")
                        .file(newImage)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isForbidden());

        // Загрузка пустой картинки возвращает 400, а запрос несуществующей картинки -> 404
        MockMultipartFile emptyImage = new MockMultipartFile(
                "image", "empty.png", MediaType.IMAGE_PNG_VALUE, new byte[0]
        );
        mockMvc.perform(multipart("/ads/" + adId + "/image")
                        .file(emptyImage)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isBadRequest());

        mockMvc.perform(get("/images/nonexistent-image.png"))
                .andExpect(status().isNotFound());

        // Загружаем аватар для other и проверяем, что он отображается в authorImage комментария
        MockMultipartFile otherAvatar = new MockMultipartFile(
                "image", "other.png", MediaType.IMAGE_PNG_VALUE, new byte[]{7, 8, 9}
        );
        mockMvc.perform(multipart("/users/me/image")
                        .file(otherAvatar)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        })
                        .with(httpBasic("other@mail.ru", "password123")))
                .andExpect(status().isOk());

        // Другой пользователь добавляет комментарий
        MvcResult createCommentResult = mockMvc.perform(post("/ads/" + adId + "/comments")
                        .with(httpBasic("other@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Great bike, is it available?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Great bike, is it available?"))
                .andExpect(jsonPath("$.authorFirstName").value("Oleg"))
                .andReturn();

        int commentId = objectMapper.readTree(createCommentResult.getResponse().getContentAsString()).get("pk").asInt();

        mockMvc.perform(get("/ads/" + adId + "/comments")
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(1))
                .andExpect(jsonPath("$.results[0].authorImage").value(
                        userRepository.findByEmail("other@mail.ru").orElseThrow().getImage()
                ));

        // Владелец объявления (но не комментария) не может изменять/удалять чужой комментарий -> 403
        mockMvc.perform(patch("/ads/" + adId + "/comments/" + commentId)
                        .with(httpBasic("owner@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Forbidden edit\"}"))
                .andExpect(status().isForbidden());

        mockMvc.perform(delete("/ads/" + adId + "/comments/" + commentId)
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isForbidden());

        // Автор комментария может обновить свой комментарий
        mockMvc.perform(patch("/ads/" + adId + "/comments/" + commentId)
                        .with(httpBasic("other@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Updated comment text\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.text").value("Updated comment text"));

        // ADMIN может редактировать чужое объявление и удалять чужой комментарий
        mockMvc.perform(patch("/ads/" + adId)
                        .with(httpBasic("admin@mail.ru", "password123"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"Admin edit\",\"price\":4000,\"description\":\"Moderated by admin\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Admin edit"));

        mockMvc.perform(delete("/ads/" + adId + "/comments/" + commentId)
                        .with(httpBasic("admin@mail.ru", "password123")))
                .andExpect(status().isOk());

        // ADMIN удаляет объявление -> 204, затем GET возвращает 404
        mockMvc.perform(delete("/ads/" + adId)
                        .with(httpBasic("admin@mail.ru", "password123")))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/ads/" + adId)
                        .with(httpBasic("owner@mail.ru", "password123")))
                .andExpect(status().isNotFound());
    }

    private void registerUser(String email, String password, String firstName, String lastName, String role) throws Exception {
        mockMvc.perform(post("/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(buildRegisterJson(email, password, firstName, lastName, role)))
                .andExpect(status().isCreated());
    }

    private String buildRegisterJson(String email, String password, String firstName, String lastName, String role) {
        return String.format(
                "{\"username\":\"%s\",\"password\":\"%s\",\"firstName\":\"%s\",\"lastName\":\"%s\",\"phone\":\"+7(999)123-45-67\",\"role\":\"%s\"}",
                email, password, firstName, lastName, role
        );
    }
}
