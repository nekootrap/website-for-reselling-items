# Платформа для перепродажи вещей (Ads Online)

Backend-приложение дипломного проекта на **Java 11** и **Spring Boot 2.7.15**.

## Описание проекта
Сервис реализует REST API для платформы объявлений по перепродаже вещей в связке с React-фронтендом (`http://localhost:3000`):
- регистрация и аутентификация пользователей (Basic Auth + `BCryptPasswordEncoder`);
- разграничение ролей `USER` и `ADMIN` (обычный пользователь меняет только свои объявления и комментарии, администратор может модерировать любые);
- управление профилем и смена пароля;
- полный CRUD для объявлений и комментариев;
- загрузка, замена, удаление и отдача изображений объявлений и аватаров пользователей.

## Используемые технологии и библиотеки
- **Java 11**, **Spring Boot 2.7.15** (`spring-boot-starter-web`, `spring-boot-starter-validation`)
- **Spring Security** (`spring-boot-starter-security`) — `SecurityFilterChain`, кастомный `CustomUserDetailsManager`, `@EnableGlobalMethodSecurity`
- **PostgreSQL** + **Spring Data JPA** + **Liquibase** — хранение данных и миграции БД (`db/changelog/*.xml`)
- **MapStruct 1.5.5.Final** + **Lombok** — маппинг `Entity ↔ DTO`
- **Springdoc OpenAPI UI 1.7.0** — документация API (`/swagger-ui.html`, `/v3/api-docs`)
- **JUnit 5**, **MockMvc**, **Spring Security Test**, **H2** — unit- и интеграционные тесты

## Запуск
1. Запустить фронтенд в Docker:
   ```bash
   docker run -p 3000:3000 --rm ghcr.io/dmitry-bizin/front-react-avito:v1.21
   ```
2. Убедиться, что PostgreSQL запущен и создана БД `ads_db` (настройки в `src/main/resources/application.properties` или через `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).
3. Запустить тесты и приложение:
   ```bash
   ./mvnw test
   ./mvnw spring-boot:run
   ```
Документация Swagger UI после запуска доступна по адресу `http://localhost:8080/swagger-ui.html`.
