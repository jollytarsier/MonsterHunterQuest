package org.example.mhwquests.mapper;

import org.example.mhwquests.dto.SearchHistoryDto;
import org.example.mhwquests.entity.SearchHistory;
import org.springframework.stereotype.Component;

@Component
public class SearchHistoryMapper {

    public SearchHistoryDto toDto(SearchHistory entity) {
        return SearchHistoryDto.builder()
                .id(entity.getId())
                .query(entity.getQuery())
                .resultsCount(entity.getResultsCount())
                .searchedAt(entity.getSearchedAt())
                .build();
    }
}