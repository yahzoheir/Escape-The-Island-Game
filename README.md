# Forbidden Island

A digital adaptation of the cooperative board game *Forbidden Island* by Matt Leacock, built in Java with Swing. 2–4 players must work together to collect four elemental artifacts before the island sinks beneath the waves.

<div style="display: flex; flex-wrap: wrap; gap: 4px;">
  <img src="docs/affichage_1.png" alt="Gameplay screenshot 1" style="width: 45%;"/>
  <img src="docs/affichage_2.png" alt="Gameplay screenshot 2" style="width: 45%;"/>
  <img src="docs/affichage_3.png" alt="Gameplay screenshot 3" style="width: 45%;"/>
  <img src="docs/affichage_4.png" alt="Gameplay screenshot 4" style="width: 45%;"/>
</div>

## Features

- **4 unique player roles** — Explorer, Engineer, Pilot, Diver, each with a distinct special ability
- **Tile flooding system** — tiles cycle through Normal → Flooded → Submerged states
- **Artifact collection** — gather 4 matching elemental keys to claim each artifact
- **Key exchange** — pass keys between players sharing the same tile
- **Animated GUI** — per-character idle animations and state-based tile visuals
- **Configurable game setup** — choose 2 to 4 players and assign roles before each game

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17+ |
| GUI | Java Swing |
| Architecture | MVC |
| Testing | JUnit 5 (Jupiter) |
| Build | IntelliJ IDEA |

## Prerequisites

- Java 17 or higher ([download](https://adoptium.net/))
- Any Java IDE (IntelliJ IDEA recommended) or the command line

## Installation & Running

```bash
git clone https://github.com/<your-username>/forbidden-island.git
cd forbidden-island
```

**From IntelliJ IDEA:**
1. Open the project folder
2. Mark `src/` as Sources Root and `test/` as Test Sources Root
3. Run `src/Main.java`

**From the command line:**
```bash
# Compile
javac -d out $(find src -name "*.java")

# Run
java -cp out Main
```

## How to Play

1. Each player takes up to **3 actions** per turn: move, dry a tile, give a key, or use a special ability
2. Collect **4 keys of the same element** (Air, Water, Fire, Earth) on the matching artifact tile to claim it
3. Win by collecting all 4 artifacts and getting every player to the **Helicopter tile**
4. Lose if the Helicopter tile or an unclaimed artifact tile sinks, or if a player is stranded

## Project Structure

```
src/
├── Main.java
├── controller/     # Game flow, player actions, UI sync, state checks
├── model/          # Joueur, Tuile, Grille, enums
├── view/           # Swing panels: grid, tiles, player info, menus
├── resources/      # Images and player animations
└── META-INF/
test/
├── controller/     # PlayerController and TileInitializer tests
└── model/          # Joueur, Tuile, Grille tests
docs/               # Screenshots and class diagram
```

## Class Diagram

![Class diagram](docs/diagramme_classes.jpg)

## Known Issues / Future Plans

- No flood card deck or random flooding events yet (tiles are manually managed)
- No save/load functionality
- Single-machine multiplayer only (hot-seat)

## Credits

Developed by **Yahia Zoheir** and **Louis Villieres**
Based on *Forbidden Island* by Matt Leacock
