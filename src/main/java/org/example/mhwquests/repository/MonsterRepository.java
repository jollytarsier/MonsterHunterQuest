package org.example.mhwquests.repository;

import org.example.mhwquests.entity.Monster;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MonsterRepository extends JpaRepository<Monster, Long> {

    Optional<Monster> findBySlug(String slug);

    List<Monster> findByNameContainingIgnoreCase(String name);
}