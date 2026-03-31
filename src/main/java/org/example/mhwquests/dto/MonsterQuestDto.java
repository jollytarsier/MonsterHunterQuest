package org.example.mhwquests.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonsterQuestDto {

    private String questSlug;
    private String questName;
    private String stars;
    private String questType;
    private String location;
    private String objective;
    private Integer health;
}