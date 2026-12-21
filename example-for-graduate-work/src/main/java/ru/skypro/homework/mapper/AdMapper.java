package ru.skypro.homework.mapper;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;
import ru.skypro.homework.dto.Ad;
import ru.skypro.homework.dto.Ads;
import ru.skypro.homework.dto.CreateOrUpdateAd;
import ru.skypro.homework.dto.ExtendedAd;
import ru.skypro.homework.entity.AdEntity;

import java.util.Collections;
import java.util.List;

/**
 * MapStruct-маппер для преобразования между сущностью {@link AdEntity} и DTO объявлений.
 */
@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface AdMapper {

    // переводим сущность объявления в краткое DTO
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "author", source = "author.id")
    Ad toDto(AdEntity entity);

    // переводим сущность объявления в расширенное DTO с контактами автора
    @Mapping(target = "pk", source = "id")
    @Mapping(target = "authorFirstName", source = "author.firstName")
    @Mapping(target = "authorLastName", source = "author.lastName")
    @Mapping(target = "email", source = "author.email")
    @Mapping(target = "phone", source = "author.phone")
    ExtendedAd toExtendedDto(AdEntity entity);

    // создаем новую сущность объявления из DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    AdEntity toEntity(CreateOrUpdateAd dto);

    // обновляем поля существующего объявления из DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "image", ignore = true)
    @Mapping(target = "author", ignore = true)
    @Mapping(target = "comments", ignore = true)
    void updateEntityFromDto(CreateOrUpdateAd dto, @MappingTarget AdEntity entity);

    // переводим список сущностей в список DTO
    List<Ad> toDtoList(List<AdEntity> entities);

    // собираем обертку Ads (всегда без null)
    default Ads toAdsDto(List<AdEntity> entities) {
        if (entities == null || entities.isEmpty()) {
            return new Ads(0, Collections.emptyList());
        }
        List<Ad> results = toDtoList(entities);
        return new Ads(results.size(), results);
    }
}
