package org.example.mhwquests.dto;

import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonsterDetailDto {

    private Long id;
    private String slug;
    private String name;
    private String description;
    private String iconUrl;
    private Integer baseHp;
    private String sizeSmall;
    private String sizeLarge;
    private String sizeKing;
    private String elementWeaknesses;
    private List<MonsterQuestDto> quests;
}