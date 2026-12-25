# Treasures of the Oceans

A Top Trumps-style card game with 60 sea creatures, playable in the browser. The game runs on a Spring Boot backend with a plain HTML, CSS and JavaScript frontend.

Every card has three stats: **Speed**, **Size** and **Danger**. You play blind: you choose a stat before seeing your own card, and the highest value takes the pile.

## Features

- 2 to 4 seats, any mix of human players and bots
- Decks from one card per player up to all 60
- Three bot types: Easy, Medium and Hard
- Bot turns played one click at a time or automatically, at three speeds
- A photo or illustration for every species, with a description and image credit in a details panel
- Recovery after connection errors: the page reloads the real game state from the server
- A Codex for browsing, searching and sorting all 60 cards

## Run it locally

You need JDK 21. Maven is downloaded by the included wrapper.

Windows:

```powershell
cd treasures
.\mvnw.cmd spring-boot:run
```

Linux or macOS:

```bash
cd treasures
sh mvnw spring-boot:run
```

Then open <http://localhost:8080>.

## Rules

1. The deck is shuffled and dealt equally. Leftover cards are not used.
2. The current player picks a stat without seeing any card.
3. Everyone reveals their top card. The highest value wins all the cards and the next turn.
4. If players tie, they replay with their next card on the same stat, and the winner takes everything.
5. Tied players with no cards left to replay are out, and the tied pile leaves the game.
6. The last player with cards wins. If nobody has any left, the game is a draw.

## How it works

The game engine is a state machine that never waits for input. Each request moves it one step, and the `status` in the response tells the browser what it can do next.

| Method | Path | Purpose |
|---|---|---|
| `POST` | `/api/games` | Create a game |
| `GET` | `/api/games/{id}` | Read the current state |
| `POST` | `/api/games/{id}/advance` | Play a bot's round, or start a human's turn |
| `POST` | `/api/games/{id}/choose` | Play the stat a human chose |
| `DELETE` | `/api/games/{id}` | Delete the game |
| `GET` | `/api/cards` | List all species for the Codex |

- **Blind play is enforced on the server.** The API never reveals which card a player holds until its round has been played.
- **Card data lives in a CSV file.** `fish_seed.csv` holds the stats, descriptions, image paths, credits and links, so adding a species needs no Java changes.
- **Games are kept in memory.** Restarting the server ends them.

### Do smarter bots win more?

The Medium and Hard bots remember cards that were played and use them to weight their choice, while the Easy bot picks at random. In simulations of thousands of games, all three win about a third of the time: when nobody can see their own card, counting cards gives no measurable advantage.

## Project structure

| Path | Contents |
|---|---|
| `treasures/` | The Spring Boot web application |
| `Treasures_of_the_Oceans/` | The original command-line version |
| `Graphics/` | A separate OpenGL/C++ version, made for a Computer Graphics course |
| `tools/cardgen/` | Generates the card images used by the OpenGL version |
| `fish_image_sources.csv` | Source and licence of every card image |

## Image credits

The images come from Wikimedia Commons and iNaturalist, under public domain, CC0, CC BY or CC BY-SA licences. `fish_image_sources.csv` lists the licence and source page for each one, and the author where known.
