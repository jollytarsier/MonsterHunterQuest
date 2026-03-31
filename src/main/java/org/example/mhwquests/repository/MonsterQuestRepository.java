package org.example.mhwquests.repository;

import org.example.mhwquests.entity.MonsterQuest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface MonsterQuestRepository extends JpaRepository<MonsterQuest, Long> {

    @Query("SELECT mq FROM MonsterQuest mq JOIN FETCH mq.quest WHERE mq.monster.id = :monsterId")
    List<MonsterQuest> findByMonsterIdWithQuest(@Param("monsterId") Long monsterId);
}