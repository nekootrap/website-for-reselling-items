package ru.skypro.homework.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;
import ru.skypro.homework.dto.Role;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.EnumType;
import javax.persistence.Enumerated;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA-сущность пользователя системы, отображаемая на таблицу {@code users}.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"password", "ads", "comments"})
public class UserEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // логин пользователя (email)
    @Column(name = "email", nullable = false, unique = true, length = 32)
    private String email;

    // зашифрованный пароль
    @Column(name = "password", nullable = false)
    private String password;

    // имя пользователя
    @Column(name = "first_name", nullable = false, length = 16)
    private String firstName;

    // фамилия пользователя
    @Column(name = "last_name", nullable = false, length = 16)
    private String lastName;

    // номер телефона
    @Column(name = "phone", nullable = false, length = 20)
    private String phone;

    // роль пользователя в системе
    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false, length = 16)
    private Role role;

    // путь к картинке аватара
    @Column(name = "image")
    private String image;

    // список объявлений этого пользователя (загружается лениво)
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<AdEntity> ads = new ArrayList<>();

    // список комментариев этого пользователя (загружается лениво)
    @OneToMany(mappedBy = "author", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommentEntity> comments = new ArrayList<>();
}
