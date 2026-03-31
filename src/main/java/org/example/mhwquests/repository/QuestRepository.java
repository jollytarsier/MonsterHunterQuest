package org.example.mhwquests.repository;

import org.example.mhwquests.entity.Quest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface QuestRepository extends JpaRepository<Quest, Long> {

    Optional<Quest> findBySlug(String slug);
}