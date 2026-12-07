package ru.skypro.homework.controller;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.nio.charset.StandardCharsets;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

// Проверяем работу эндпоинтов первого этапа и генерацию OpenAPI
@SpringBootTest
@AutoConfigureMockMvc
class ControllerEndpointsTest {

    @Autowired
    private MockMvc mockMvc;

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
    @WithMockUser
    void usersEndpointsShouldReturnDefaultResponses() throws Exception {
        mockMvc.perform(get("/users/me"))
                .andExpect(status().isOk());

        mockMvc.perform(patch("/users/me")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"firstName\":\"Ivan\",\"lastName\":\"Ivanov\",\"phone\":\"+7(999)123-45-67\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.firstName").value("Ivan"));

        mockMvc.perform(post("/users/set_password")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"currentPassword\":\"password1\",\"newPassword\":\"password2\"}"))
                .andExpect(status().isOk());

        MockMultipartFile image = new MockMultipartFile(
                "image", "avatar.png", MediaType.IMAGE_PNG_VALUE, new byte[]{1, 2, 3}
        );
        mockMvc.perform(multipart("/users/me/image")
                        .file(image)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        }))
                .andExpect(status().isOk());
    }

    @Test
    @WithMockUser
    void adsEndpointsShouldReturnExpectedStatusesAndBodies() throws Exception {
        MockMultipartFile properties = new MockMultipartFile(
                "properties",
                "",
                MediaType.APPLICATION_JSON_VALUE,
                "{\"title\":\"Bike\",\"price\":5000,\"description\":\"Good condition bike\"}".getBytes(StandardCharsets.UTF_8)
        );
        MockMultipartFile image = new MockMultipartFile(
                "image", "bike.jpg", MediaType.IMAGE_JPEG_VALUE, new byte[]{1, 2, 3}
        );

        mockMvc.perform(multipart("/ads")
                        .file(properties)
                        .file(image))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.pk").value(0))
                .andExpect(jsonPath("$.title").value("Bike"));

        mockMvc.perform(get("/ads/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").value(1));

        mockMvc.perform(patch("/ads/1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"title\":\"New bike\",\"price\":4500,\"description\":\"Updated description\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").value(1))
                .andExpect(jsonPath("$.title").value("New bike"));

        mockMvc.perform(get("/ads/me"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.results").isArray());

        mockMvc.perform(patch("/ads/1/image")
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        }))
                .andExpect(status().is4xxClientError());

        mockMvc.perform(multipart("/ads/1/image")
                        .file(image)
                        .with(request -> {
                            request.setMethod("PATCH");
                            return request;
                        }))
                .andExpect(status().isOk());

        mockMvc.perform(delete("/ads/1"))
                .andExpect(status().isNoContent());
    }

    @Test
    @WithMockUser
    void commentsEndpointsShouldReturnExpectedStatusesAndBodies() throws Exception {
        mockMvc.perform(get("/ads/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(0))
                .andExpect(jsonPath("$.results").isArray());

        mockMvc.perform(post("/ads/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Great bike, is it available?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").value(0))
                .andExpect(jsonPath("$.text").value("Great bike, is it available?"));

        mockMvc.perform(patch("/ads/1/comments/2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"text\":\"Updated comment text\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.pk").value(2))
                .andExpect(jsonPath("$.text").value("Updated comment text"));

        mockMvc.perform(delete("/ads/1/comments/2"))
                .andExpect(status().isOk());
    }
}
