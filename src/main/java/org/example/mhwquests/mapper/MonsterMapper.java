package org.example.mhwquests.mapper;

import org.example.mhwquests.dto.MonsterDetailDto;
import org.example.mhwquests.dto.MonsterListItemDto;
import org.example.mhwquests.dto.MonsterQuestDto;
import org.example.mhwquests.entity.Monster;
import org.example.mhwquests.entity.MonsterQuest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class MonsterMapper {

    public MonsterListItemDto toListItem(Monster monster) {
        return MonsterListItemDto.builder()
                .id(monster.getId())
                .slug(monster.getSlug())
                .name(monster.getName())
                .iconUrl(monster.getIconUrl())
                .elementWeaknesses(monster.getElementWeaknesses())
                .build();
    }

    public MonsterDetailDto toDetail(Monster monster, List<MonsterQuest> monsterQuests) {
        List<MonsterQuestDto> questDtos = monsterQuests.stream()
                .map(this::toMonsterQuestDto)
                .toList();

        return MonsterDetailDto.builder()
                .id(monster.getId())
                .slug(monster.getSlug())
                .name(monster.getName())
                .description(monster.getDescription())
                .iconUrl(monster.getIconUrl())
                .baseHp(monster.getBaseHp())
                .sizeSmall(monster.getSizeSmall())
                .sizeLarge(monster.getSizeLarge())
                .sizeKing(monster.getSizeKing())
                .elementWeaknesses(monster.getElementWeaknesses())
                .quests(questDtos)
                .build();
    }

    private MonsterQuestDto toMonsterQuestDto(MonsterQuest mq) {
        return MonsterQuestDto.builder()
                .questSlug(mq.getQuest().getSlug())
                .questName(mq.getQuest().getName())
                .stars(mq.getQuest().getStars())
                .questType(mq.getQuest().getQuestType())
                .location(mq.getQuest().getLocation())
                .objective(mq.getQuest().getObjective())
                .health(mq.getHealth())
                .build();
    }
}