package org.example.mhwquests.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.mhwquests.dto.MonsterDetailDto;
import org.example.mhwquests.dto.MonsterListItemDto;
import org.example.mhwquests.dto.SearchHistoryDto;
import org.example.mhwquests.entity.Monster;
import org.example.mhwquests.entity.MonsterQuest;
import org.example.mhwquests.entity.Quest;
import org.example.mhwquests.entity.SearchHistory;
import org.example.mhwquests.mapper.MonsterMapper;
import org.example.mhwquests.mapper.SearchHistoryMapper;
import org.example.mhwquests.repository.MonsterQuestRepository;
import org.example.mhwquests.repository.MonsterRepository;
import org.example.mhwquests.repository.QuestRepository;
import org.example.mhwquests.repository.SearchHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class MonsterService {

    private final MonsterRepository monsterRepository;
    private final QuestRepository questRepository;
    private final MonsterQuestRepository monsterQuestRepository;
    private final SearchHistoryRepository searchHistoryRepository;
    private final KiranicoParserService parser;
    private final MonsterMapper monsterMapper;
    private final SearchHistoryMapper searchHistoryMapper;

    @Transactional
    public List<MonsterListItemDto> getAllMonsters() throws IOException {
        List<Monster> cached = monsterRepository.findAll();
        if (!cached.isEmpty()) {
            return cached.stream().map(monsterMapper::toListItem).toList();
        }
        return fetchAndCacheMonsterList();
    }

    @Transactional
    public List<MonsterListItemDto> refreshMonsterList() throws IOException {
        return fetchAndCacheMonsterList();
    }

    private List<MonsterListItemDto> fetchAndCacheMonsterList() throws IOException {
        List<KiranicoParserService.MonsterStub> stubs = parser.parseMonsterList();

        for (KiranicoParserService.MonsterStub stub : stubs) {
            Monster existing = monsterRepository.findBySlug(stub.slug()).orElse(null);
            if (existing == null) {
                Monster monster = Monster.builder()
                        .slug(stub.slug())
                        .name(stub.name())
                        .iconUrl(stub.iconUrl())
                        .elementWeaknesses(stub.elementWeaknesses())
                        .cachedAt(LocalDateTime.now())
                        .build();
                monsterRepository.save(monster);
            } else {
                existing.setName(stub.name());
                existing.setIconUrl(stub.iconUrl());
                existing.setElementWeaknesses(stub.elementWeaknesses());
                existing.setCachedAt(LocalDateTime.now());
                monsterRepository.save(existing);
            }
        }

        return monsterRepository.findAll().stream().map(monsterMapper::toListItem).toList();
    }

    @Transactional
    public MonsterDetailDto getMonsterDetail(String slug) throws IOException {
        Monster monster = monsterRepository.findBySlug(slug).orElse(null);

        if (monster == null || monster.getDescription() == null) {
            monster = fetchAndCacheMonsterDetail(slug, monster);
        }

        List<MonsterQuest> monsterQuests = monsterQuestRepository.findByMonsterIdWithQuest(monster.getId());
        return monsterMapper.toDetail(monster, monsterQuests);
    }

    private Monster fetchAndCacheMonsterDetail(String slug, Monster existing) throws IOException {
        Monster parsed = parser.parseMonsterDetail(slug);
        List<KiranicoParserService.ParsedMonsterQuest> parsedQuests = parser.parseMonsterQuests(slug);

        Monster monster = existing != null ? existing : Monster.builder().slug(slug).build();
        monster.setName(parsed.getName());
        monster.setDescription(parsed.getDescription());
        monster.setIconUrl(parsed.getIconUrl());
        monster.setBaseHp(parsed.getBaseHp());
        monster.setSizeSmall(parsed.getSizeSmall());
        monster.setSizeLarge(parsed.getSizeLarge());
        monster.setSizeKing(parsed.getSizeKing());
        monster.setCachedAt(LocalDateTime.now());
        monster = monsterRepository.save(monster);

        for (KiranicoParserService.ParsedMonsterQuest pq : parsedQuests) {
            Quest quest = questRepository.findBySlug(pq.questSlug()).orElseGet(() ->
                    questRepository.save(Quest.builder()
                            .slug(pq.questSlug())
                            .name(pq.questName())
                            .stars(pq.stars())
                            .location(pq.location())
                            .objective(pq.objective())
                            .build())
            );

            boolean linkExists = monsterQuestRepository
                    .findByMonsterIdWithQuest(monster.getId())
                    .stream()
                    .anyMatch(mq -> mq.getQuest().getSlug().equals(pq.questSlug()));

            if (!linkExists) {
                MonsterQuest mq = MonsterQuest.builder()
                        .monster(monster)
                        .quest(quest)
                        .health(pq.health())
                        .build();
                monsterQuestRepository.save(mq);
            }
        }

        return monster;
    }

    @Transactional
    public List<MonsterListItemDto> searchMonsters(String query) throws IOException {
        List<Monster> found = monsterRepository.findByNameContainingIgnoreCase(query);

        if (found.isEmpty()) {
            getAllMonsters();
            found = monsterRepository.findByNameContainingIgnoreCase(query);
        }

        SearchHistory history = SearchHistory.builder()
                .query(query)
                .resultsCount(found.size())
                .searchedAt(LocalDateTime.now())
                .build();
        searchHistoryRepository.save(history);

        return found.stream().map(monsterMapper::toListItem).toList();
    }

    @Transactional(readOnly = true)
    public List<SearchHistoryDto> getSearchHistory() {
        return searchHistoryRepository.findTop20ByOrderBySearchedAtDesc()
                .stream()
                .map(searchHistoryMapper::toDto)
                .toList();
    }
}