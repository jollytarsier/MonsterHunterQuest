package org.example.mhwquests.controller;

import lombok.RequiredArgsConstructor;
import org.example.mhwquests.dto.MonsterDetailDto;
import org.example.mhwquests.dto.MonsterListItemDto;
import org.example.mhwquests.dto.SearchHistoryDto;
import org.example.mhwquests.service.MonsterService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/monsters")
@RequiredArgsConstructor
public class MonsterApiController {

    private final MonsterService monsterService;

    @GetMapping
    public ResponseEntity<List<MonsterListItemDto>> getAll() throws IOException {
        return ResponseEntity.ok(monsterService.getAllMonsters());
    }

    @GetMapping("/search")
    public ResponseEntity<List<MonsterListItemDto>> search(@RequestParam String q) throws IOException {
        return ResponseEntity.ok(monsterService.searchMonsters(q));
    }

    @GetMapping("/{category}/{slug}")
    public ResponseEntity<MonsterDetailDto> getDetail(
            @PathVariable String category,
            @PathVariable String slug) throws IOException {
        return ResponseEntity.ok(monsterService.getMonsterDetail(category + "/" + slug));
    }

    @PostMapping("/refresh")
    public ResponseEntity<List<MonsterListItemDto>> refresh() throws IOException {
        return ResponseEntity.ok(monsterService.refreshMonsterList());
    }

    @GetMapping("/history")
    public ResponseEntity<List<SearchHistoryDto>> getHistory() {
        return ResponseEntity.ok(monsterService.getSearchHistory());
    }
}