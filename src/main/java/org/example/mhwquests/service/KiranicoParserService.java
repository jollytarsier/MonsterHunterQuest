package org.example.mhwquests.service;

import lombok.extern.slf4j.Slf4j;
import org.example.mhwquests.entity.Monster;
import org.example.mhwquests.entity.MonsterQuest;
import org.example.mhwquests.entity.Quest;
import org.jsoup.Jsoup;
import org.jsoup.nodes.Document;
import org.jsoup.nodes.Element;
import org.jsoup.select.Elements;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

@Slf4j
@Service
public class KiranicoParserService {

    private static final String BASE_URL = "https://mhworld.kiranico.com/en";
    private static final String MONSTERS_URL = BASE_URL + "/monsters";

    private Document fetchPage(String url) throws IOException {
        return Jsoup.connect(url)
                .userAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) " +
                        "AppleWebKit/537.36 (KHTML, like Gecko) " +
                        "Chrome/122.0.0.0 Safari/537.36")
                .header("Accept-Language", "en-US,en;q=0.9")
                .header("Accept", "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8")
                .referrer("https://google.com")
                .timeout(10_000)
                .get();
    }

    public List<MonsterStub> parseMonsterList() throws IOException {
        log.info("Parsing monsters list from {}", MONSTERS_URL);
        Document doc = fetchPage(MONSTERS_URL);

        List<MonsterStub> result = new ArrayList<>();

        Elements rows = doc.select("table tbody tr");
        for (Element row : rows) {
            Element link = row.selectFirst("td a[href]");
            Element icon = row.selectFirst("td img.img-fluid");
            if (link == null) continue;

            String href = link.attr("href");
            String name = link.text().trim();
            String slug = extractSlugFromUrl(href);
            String iconUrl = icon != null ? icon.attr("src") : "";

            List<String> weaknesses = new ArrayList<>();
            Elements weaknessCells = row.select("td.text-center");
            for (Element cell : weaknessCells) {
                Element img = cell.selectFirst("img");
                String val = cell.text().trim();
                if (img != null && !val.isEmpty()) {
                    String src = img.attr("src");
                    String elementName = resolveElementName(src);
                    weaknesses.add(elementName + ":" + val);
                }
            }

            result.add(new MonsterStub(slug, name, iconUrl, String.join(",", weaknesses)));
        }

        log.info("Parsed {} monsters", result.size());
        return result;
    }

    public Monster parseMonsterDetail(String slug) throws IOException {
        String url = MONSTERS_URL + "/" + slug;
        log.info("Parsing monster detail from {}", url);
        Document doc = fetchPage(url);

        String name = "";
        Element nameEl = doc.selectFirst(".project-title .align-self-center");
        if (nameEl != null) name = nameEl.text().trim();

        String description = "";
        Element descEl = doc.selectFirst(".project-info .col-sm-6");
        if (descEl != null) description = descEl.text().trim();

        String iconUrl = "";
        Element iconEl = doc.selectFirst(".project-title img");
        if (iconEl != null) iconUrl = iconEl.attr("src");

        Integer baseHp = null;
        Element hpEl = doc.selectFirst(".balance-table strong");
        if (hpEl != null) {
            try {
                baseHp = Integer.parseInt(hpEl.text().replaceAll("[^0-9]", ""));
            } catch (NumberFormatException ignored) {}
        }

        String sizeSmall = "", sizeLarge = "", sizeKing = "";
        Elements sizeRows = doc.select(".balance-table tr");
        for (Element row : sizeRows) {
            Elements tds = row.select("td");
            if (tds.size() >= 3) {
                String t0 = tds.get(0).text().trim();
                String t1 = tds.get(1).text().trim();
                String t2 = tds.get(2).text().trim();
                if (t0.contains("cm") || t1.contains("cm") || t2.contains("cm")) {
                    sizeSmall = t0.replaceAll("[^0-9.,≤≥]", "").trim();
                    sizeLarge = t1.replaceAll("[^0-9.,≤≥]", "").trim();
                    sizeKing  = t2.replaceAll("[^0-9.,≤≥]", "").trim();
                }
            }
        }

        Monster monster = Monster.builder()
                .slug(slug)
                .name(name)
                .description(description)
                .iconUrl(iconUrl)
                .baseHp(baseHp)
                .sizeSmall(sizeSmall)
                .sizeLarge(sizeLarge)
                .sizeKing(sizeKing)
                .build();

        return monster;
    }

    public List<ParsedMonsterQuest> parseMonsterQuests(String monsterSlug) throws IOException {
        String url = MONSTERS_URL + "/" + monsterSlug;
        log.info("Parsing quests for monster {} from {}", monsterSlug, url);
        Document doc = fetchPage(url);

        List<ParsedMonsterQuest> result = new ArrayList<>();

        Element questSection = findSectionTable(doc, "Quest");
        if (questSection == null) {
            log.warn("No quest table found for {}", monsterSlug);
            return result;
        }

        Elements rows = questSection.select("tbody tr");
        for (Element row : rows) {
            Element questLink = row.selectFirst("td a[href]");
            if (questLink == null) continue;

            String href = questLink.attr("href");
            String questSlug = extractQuestSlugFromUrl(href);
            String fullName = questLink.text().trim();

            String stars = "";
            String questName = fullName;
            if (fullName.contains(" ")) {
                stars = fullName.substring(0, fullName.indexOf(" ")).trim();
                questName = fullName.substring(fullName.indexOf(" ") + 1).trim();
            }

            Elements cells = row.select("td");
            Integer health = null;
            if (cells.size() > 1) {
                try {
                    health = Integer.parseInt(cells.get(1).text().replaceAll("[^0-9]", ""));
                } catch (NumberFormatException ignored) {}
            }

            String location = "";
            String objective = "";
            Element locEl = row.selectFirst("small");
            if (locEl != null) location = locEl.text().trim();
            Elements divs = row.select("td:first-child div");
            if (divs.size() > 1) objective = divs.get(1).text().trim();

            result.add(new ParsedMonsterQuest(questSlug, questName, stars, location, objective, health));
        }

        log.info("Parsed {} quests for {}", result.size(), monsterSlug);
        return result;
    }

    private Element findSectionTable(Document doc, String sectionTitle) {
        Elements headers = doc.select("h6.element-header");
        for (Element header : headers) {
            if (header.text().trim().equalsIgnoreCase(sectionTitle)) {
                Element next = header.nextElementSibling();
                while (next != null) {
                    Element table = next.selectFirst("table");
                    if (table != null) return table.parent();
                    next = next.nextElementSibling();
                }
            }
        }
        return null;
    }

    private String extractSlugFromUrl(String url) {
        String[] parts = url.split("/");
        if (parts.length >= 2) {
            return parts[parts.length - 2] + "/" + parts[parts.length - 1];
        }
        return url;
    }

    private String extractQuestSlugFromUrl(String url) {
        String[] parts = url.split("/");
        if (parts.length >= 2) {
            return parts[parts.length - 2] + "/" + parts[parts.length - 1];
        }
        return url;
    }

    private String resolveElementName(String iconSrc) {
        if (iconSrc.contains("element_1")) return "Fire";
        if (iconSrc.contains("element_2")) return "Water";
        if (iconSrc.contains("element_3")) return "Thunder";
        if (iconSrc.contains("element_4")) return "Ice";
        if (iconSrc.contains("element_5")) return "Dragon";
        return "Unknown";
    }

    public record MonsterStub(String slug, String name, String iconUrl, String elementWeaknesses) {}

    public record ParsedMonsterQuest(String questSlug, String questName, String stars,
                                     String location, String objective, Integer health) {}
}