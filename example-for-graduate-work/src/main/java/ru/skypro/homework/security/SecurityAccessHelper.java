package ru.skypro.homework.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.UserEntity;

/**
 * Вспомогательный класс для проверки прав доступа к объявлениям и комментариям.
 */
public final class SecurityAccessHelper {

    private SecurityAccessHelper() {
    }

    /**
     * Проверяет, является ли текущий пользователь автором ресурса или администратором ({@code ADMIN}).
     *
     * @param author         автор изменяемого или удаляемого ресурса
     * @param currentUser    текущий авторизованный пользователь из БД
     * @param authentication данные аутентификации Spring Security
     * @throws AccessDeniedException если у пользователя нет прав на изменение чужого ресурса
     */
    public static void verifyAuthorOrAdmin(UserEntity author, UserEntity currentUser, Authentication authentication) {
        boolean isAdmin = currentUser.getRole() == Role.ADMIN
                || (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> (ApiConstants.ROLE_PREFIX + Role.ADMIN.name()).equals(authority.getAuthority())));

        if (!isAdmin && !author.equals(currentUser)) {
            throw new AccessDeniedException("Недостаточно прав для изменения или удаления чужого ресурса");
        }
    }
}
