package ru.skypro.homework.service;

import org.springframework.security.core.Authentication;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;

/**
 * Сервис для создания, просмотра, обновления и удаления объявлений.
 */
public interface AdService {

    /**
     * Возвращает список всех объявлений в системе.
     *
     * @return обёртка {@link Ads} со списком объявлений и их количеством
     */
    Ads getAllAds();

    /**
     * Создаёт новое объявление с прикреплённым изображением.
     *
     * @param properties параметры объявления (заголовок, цена, описание)
     * @param image      файл изображения объявления
     * @param userEmail  логин (email) автора объявления
     * @return созданное объявление в формате {@link Ad}
     */
    Ad addAd(CreateOrUpdateAd properties, MultipartFile image, String userEmail);

    /**
     * Возвращает подробную информацию об объявлении по его идентификатору.
     *
     * @param id идентификатор объявления
     * @return расширенное DTO {@link ExtendedAd} с контактами автора
     */
    ExtendedAd getAd(Integer id);

    /**
     * Удаляет объявление, если текущий пользователь является автором или администратором.
     *
     * @param id             идентификатор объявления
     * @param authentication данные аутентификации текущего пользователя
     */
    void removeAd(Integer id, Authentication authentication);

    /**
     * Обновляет заголовок, цену и описание объявления при наличии прав доступа.
     *
     * @param id             идентификатор объявления
     * @param properties     новые данные объявления
     * @param authentication данные аутентификации текущего пользователя
     * @return обновлённое объявление {@link Ad}
     */
    Ad updateAd(Integer id, CreateOrUpdateAd properties, Authentication authentication);

    /**
     * Возвращает список объявлений, созданных текущим пользователем.
     *
     * @param userEmail логин (email) текущего пользователя
     * @return обёртка {@link Ads} с объявлениями пользователя
     */
    Ads getAdsMe(String userEmail);

    /**
     * Обновляет изображение объявления при наличии прав доступа.
     *
     * @param id             идентификатор объявления
     * @param image          новый файл изображения
     * @param authentication данные аутентификации текущего пользователя
     * @return массив байтов сохранённого изображения
     */
    byte[] updateImage(Integer id, MultipartFile image, Authentication authentication);
}
