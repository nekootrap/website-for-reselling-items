# Платформа для перепродажи вещей (Ads Online)

Серверная часть (backend) веб-приложения для публикации объявлений, комментариев и управления профилями пользователей на базе **Java 11** и **Spring Boot**.

## 📌 Описание проекта

Приложение реализует REST API согласно спецификации `openapi.yaml` и работает в связке с готовым React-фронтендом (`front-react-avito:v1.21` на `http://localhost:3000`).

Основные возможности:
- **Регистрация и вход пользователей** с использованием HTTP Basic Authentication и шифрованием паролей (`BCrypt`).
- **Ролевая модель доступа (`USER` и `ADMIN`):**
  - обычные пользователи (`USER`) могут управлять только своими объявлениями и комментариями;
  - администраторы (`ADMIN`) могут редактировать и удалять любые объявления и комментарии.
- **Профиль пользователя:** просмотр и редактирование данных профиля, смена пароля, загрузка и обновление аватара.
- **Объявления:** публичный просмотр списка всех объявлений, создание объявления с фотографией, просмотр расширенной карточки товара, список собственных объявлений, обновление текста/цены/фото, удаление.
- **Комментарии:** просмотр, добавление, редактирование и удаление комментариев к объявлениям.
- **Работа с изображениями:** сохранение картинок объявлений и аватаров в файловой системе сервера и их отдача по HTTP.

## 🛠 Стек технологий и библиотеки

- **Язык и платформа:** Java 11 (совместимо со сборкой на JDK 17), Spring Boot 2.7.15
- **Web / REST:** Spring Web (`spring-boot-starter-web`), Spring Validation (`spring-boot-starter-validation`)
- **Безопасность:** Spring Security (`spring-boot-starter-security`), `BCryptPasswordEncoder`
- **База данных и миграции:** PostgreSQL (`org.postgresql:postgresql`), Spring Data JPA / Hibernate (`spring-boot-starter-data-jpa`), Liquibase (`liquibase-core`)
- **Маппинг и утилиты:** MapStruct `1.5.5.Final`, Lombok
- **Документация API:** Springdoc OpenAPI / Swagger UI (`springdoc-openapi-ui:1.7.0`)
- **Тестирование:** JUnit 5, Spring Boot Test, Spring Security Test, MockMvc, H2 Database (`MODE=PostgreSQL`)
- **Контейнеризация:** Docker (запуск фронтенда и `Dockerfile` для бэкенда)

## 📁 Структура проекта

Исходный код приложения расположен в каталоге `example-for-graduate-work`:
- `controller` — REST-контроллеры (`AuthController`, `UsersController`, `AdsController`, `CommentsController`, `ImageController`)
- `service` / `service.impl` — сервисный слой с бизнес-логикой и транзакциями
- `security` — `CustomUserDetails`, `CustomUserDetailsManager`, `SecurityAccessHelper`
- `entity` — JPA-сущности (`UserEntity`, `AdEntity`, `CommentEntity`)
- `repository` — репозитории Spring Data JPA
- `mapper` — MapStruct-мапперы (`UserMapper`, `AdMapper`, `CommentMapper`)
- `dto` — DTO-модели по спецификации OpenAPI
- `exception` — обработка исключений (`GlobalExceptionHandler`)
- `config` / `filter` / `constant` — настройки безопасности, CORS-фильтр и константы
- `resources/db/changelog` — скрипты миграций Liquibase

## 🚀 Запуск проекта

### 1. Запуск фронтенда (Docker)
```bash
docker run -p 3000:3000 --rm ghcr.io/dmitry-bizin/front-react-avito:v1.21
```
Фронтенд будет доступен по адресу `http://localhost:3000`.

### 2. Настройка базы данных PostgreSQL
Создайте базу данных `ads_db` и при необходимости задайте параметры подключения через переменные среды (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`) или в `example-for-graduate-work/src/main/resources/application.properties`. Таблицы создадутся автоматически через Liquibase при старте приложения.

### 3. Запуск бэкенда и тестов
```bash
cd example-for-graduate-work
./mvnw test
./mvnw spring-boot:run
```
После запуска:
- Бэкенд доступен на `http://localhost:8080`
- Swagger UI доступен на `http://localhost:8080/swagger-ui.html`
