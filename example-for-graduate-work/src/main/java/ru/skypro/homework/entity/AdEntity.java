package ru.skypro.homework.entity;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.ToString;

import javax.persistence.CascadeType;
import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.FetchType;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;
import javax.persistence.JoinColumn;
import javax.persistence.ManyToOne;
import javax.persistence.OneToMany;
import javax.persistence.Table;
import java.util.ArrayList;
import java.util.List;

/**
 * JPA-сущность объявления, отображаемая на таблицу {@code ads}.
 */
@Entity
@Table(name = "ads")
@Getter
@Setter
@NoArgsConstructor
@EqualsAndHashCode(of = "id")
@ToString(exclude = {"author", "comments"})
public class AdEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    // заголовок объявления
    @Column(name = "title", nullable = false, length = 32)
    private String title;

    // цена товара
    @Column(name = "price", nullable = false)
    private Integer price;

    // описание товара
    @Column(name = "description", nullable = false, length = 64)
    private String description;

    // путь к картинке объявления
    @Column(name = "image")
    private String image;

    // автор объявления (связь с таблицей users, ленивая загрузка)
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id", nullable = false)
    private UserEntity author;

    // комментарии под этим объявлением (ленивая загрузка)
    @OneToMany(mappedBy = "ad", fetch = FetchType.LAZY, cascade = CascadeType.ALL, orphanRemoval = true)
    private List<CommentEntity> comments = new ArrayList<>();
}
