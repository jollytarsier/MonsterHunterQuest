# MHW Quests Catalog

A Spring Boot web application — a catalog of monsters from **Monster Hunter: World**. The app scrapes data from [kiranico.com](https://mhworld.kiranico.com) using Jsoup, displays a searchable list of monsters, and for each monster shows detailed info along with the quests it appears in.

Search history is persisted in a file-based H2 database, so the app also keeps a cached record of previously visited monsters.

## How It Works

1. On the main page the user sees a list of monsters with a search field — data is parsed from the kiranico monsters page on demand.
2. Clicking a monster opens its detail page: description, health, size crowns, elemental weaknesses, and a table of quests the monster appears in — all scraped live from kiranico.
3. Every search query is saved to the H2 database as search history.

## Tech Stack

| Layer      | Technology                          |
|------------|-------------------------------------|
| Backend    | Java 17+, Spring Boot 3.x           |
| Web        | Spring Web, Thymeleaf               |
| Database   | H2 (file mode), Spring Data JPA     |
| Parsing    | Jsoup                               |
| Utilities  | Lombok                              |

## Requirements

- **Java 17+**
- **Maven 3.8+**
- Internet access (the app parses live data from kiranico.com)

## Run

```bash
mvn spring-boot:run
```

Then open [http://localhost:8080](http://localhost:8080) in your browser.

> H2 console is available at `/h2-console` (JDBC URL: `jdbc:h2:file:./data/mhwdb`).