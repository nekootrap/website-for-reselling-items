package ru.skypro.homework.security;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import ru.skypro.homework.constant.ApiConstants;
import ru.skypro.homework.dto.Role;
import ru.skypro.homework.entity.UserEntity;

// Утилита для проверки прав владельца ресурса или роли ADMIN
public final class SecurityAccessHelper {

    private SecurityAccessHelper() {
    }

    public static void verifyAuthorOrAdmin(UserEntity author, UserEntity currentUser, Authentication authentication) {
        boolean isAdmin = currentUser.getRole() == Role.ADMIN
                || (authentication != null && authentication.getAuthorities().stream()
                .anyMatch(authority -> (ApiConstants.ROLE_PREFIX + Role.ADMIN.name()).equals(authority.getAuthority())));

        if (!isAdmin && !author.equals(currentUser)) {
            throw new AccessDeniedException("Недостаточно прав для изменения или удаления чужого ресурса");
        }
    }
}
