package org.example.mhwquests.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "monsters")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Monster {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String slug;

    @Column(nullable = false)
    private String name;

    @Column(length = 1000)
    private String description;

    private String iconUrl;

    private Integer baseHp;

    private String sizeSmall;
    private String sizeLarge;
    private String sizeKing;

    @Column(length = 500)
    private String elementWeaknesses;

    private LocalDateTime cachedAt;

    @OneToMany(mappedBy = "monster", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private List<MonsterQuest> monsterQuests = new ArrayList<>();
}