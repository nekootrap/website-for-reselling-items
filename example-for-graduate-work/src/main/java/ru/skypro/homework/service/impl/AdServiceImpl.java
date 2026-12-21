package ru.skypro.homework.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;
import ru.skypro.homework.entity.UserEntity;
import ru.skypro.homework.exception.ResourceNotFoundException;
import ru.skypro.homework.mapper.AdMapper;
import ru.skypro.homework.repository.AdRepository;
import ru.skypro.homework.security.SecurityAccessHelper;
import ru.skypro.homework.service.AdService;
import ru.skypro.homework.service.ImageService;
import ru.skypro.homework.service.UserService;

/**
 * Реализация сервиса управления объявлениями с проверкой прав автора и роли администратора.
 */
@Service
@RequiredArgsConstructor
public class AdServiceImpl implements AdService {

    private final AdRepository adRepository;
    private final AdMapper adMapper;
    private final UserService userService;
    private final ImageService imageService;

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Ads getAllAds() {
        return adMapper.toAdsDto(adRepository.findAll());
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Ad addAd(CreateOrUpdateAd properties, MultipartFile image, String userEmail) {
        UserEntity author = userService.findUserEntityByEmail(userEmail);
        AdEntity entity = adMapper.toEntity(properties);
        entity.setAuthor(author);
        entity.setImage(imageService.saveImage(image));
        return adMapper.toDto(adRepository.save(entity));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public ExtendedAd getAd(Integer id) {
        return adMapper.toExtendedDto(findAdOrThrow(id));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public void removeAd(Integer id, Authentication authentication) {
        AdEntity ad = findAdForModification(id, authentication);
        String oldImage = ad.getImage();
        adRepository.delete(ad);
        imageService.deleteImage(oldImage);
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public Ad updateAd(Integer id, CreateOrUpdateAd properties, Authentication authentication) {
        AdEntity ad = findAdForModification(id, authentication);
        adMapper.updateEntityFromDto(properties, ad);
        return adMapper.toDto(adRepository.save(ad));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional(readOnly = true)
    public Ads getAdsMe(String userEmail) {
        return adMapper.toAdsDto(adRepository.findAllByAuthorEmail(userEmail));
    }

    /**
     * {@inheritDoc}
     */
    @Override
    @Transactional
    public byte[] updateImage(Integer id, MultipartFile image, Authentication authentication) {
        AdEntity ad = findAdForModification(id, authentication);
        String oldImage = ad.getImage();
        String newImageUrl = imageService.saveImage(image);
        ad.setImage(newImageUrl);
        adRepository.save(ad);
        imageService.deleteImage(oldImage);
        String fileName = newImageUrl.substring(newImageUrl.lastIndexOf('/') + 1);
        return imageService.loadImage(fileName);
    }

    private AdEntity findAdForModification(Integer id, Authentication authentication) {
        AdEntity ad = findAdOrThrow(id);
        UserEntity currentUser = userService.findUserEntityByEmail(authentication.getName());
        SecurityAccessHelper.verifyAuthorOrAdmin(ad.getAuthor(), currentUser, authentication);
        return ad;
    }

    private AdEntity findAdOrThrow(Integer id) {
        return adRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Объявление не найдено: " + id));
    }
}
