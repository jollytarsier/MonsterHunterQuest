package org.example.mhwquests.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SearchHistoryDto {

    private Long id;
    private String query;
    private Integer resultsCount;
    private LocalDateTime searchedAt;
}