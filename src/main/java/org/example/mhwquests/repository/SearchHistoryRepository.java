package org.example.mhwquests.repository;

import org.example.mhwquests.entity.SearchHistory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SearchHistoryRepository extends JpaRepository<SearchHistory, Long> {

    List<SearchHistory> findTop20ByOrderBySearchedAtDesc();
}