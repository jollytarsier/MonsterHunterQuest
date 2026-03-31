package org.example.mhwquests.dto;

import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MonsterListItemDto {

    private Long id;
    private String slug;
    private String name;
    private String iconUrl;
    private String elementWeaknesses;
}