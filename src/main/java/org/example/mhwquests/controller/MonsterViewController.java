package org.example.mhwquests.controller;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.example.mhwquests.dto.MonsterDetailDto;
import org.example.mhwquests.dto.MonsterListItemDto;
import org.example.mhwquests.service.MonsterService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.List;

@Slf4j
@Controller
@RequiredArgsConstructor
public class MonsterViewController {

    private final MonsterService monsterService;

    @GetMapping("/")
    public String index(Model model) {
        model.addAttribute("searchHistory", monsterService.getSearchHistory());
        return "index";
    }

    @GetMapping("/monsters")
    public String monsters(
            @RequestParam(required = false) String q,
            Model model) throws IOException {

        List<MonsterListItemDto> monsters;

        if (q != null && !q.isBlank()) {
            monsters = monsterService.searchMonsters(q);
            model.addAttribute("query", q);
        } else {
            monsters = monsterService.getAllMonsters();
        }

        model.addAttribute("monsters", monsters);
        model.addAttribute("searchHistory", monsterService.getSearchHistory());
        return "monsters";
    }

    @GetMapping("/monsters/{category}/{slug}")
    public String monsterDetail(
            @PathVariable String category,
            @PathVariable String slug,
            Model model) throws IOException {

        MonsterDetailDto monster = monsterService.getMonsterDetail(category + "/" + slug);
        model.addAttribute("monster", monster);
        return "monster-detail";
    }

    @GetMapping("/history")
    public String history(Model model) {
        model.addAttribute("searchHistory", monsterService.getSearchHistory());
        return "history";
    }

    @ExceptionHandler(IOException.class)
    public String handleIoException(IOException e, Model model) {
        log.error("Failed to fetch data from kiranico", e);
        model.addAttribute("error", "Failed to load data. Kiranico may be unavailable. Try again later.");
        return "error";
    }
}