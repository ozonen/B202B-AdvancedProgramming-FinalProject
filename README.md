<p align="center"><img src="docs/title.png" alt="The Forgotten" width="600"></p>


A 2D roguelike deckbuilder written in Java and JavaFX for the B202 Advanced Programming module at Gisma University of Applied Sciences.

You choose the Knight, the Sorcerer or the Thief and climb a map of rooms to the Heretic-Lord. Fights are turn based and played with cards. Every card costs mana, the enemy always shows what it will do next, and each class has its own fixed deck and its own way of playing.

- Video demonstration: 
- Report: 

![Main menu](docs/screenshots/menu.png)

## Requirements

- JDK 24
- Maven (bundled with IntelliJ IDEA)
- JavaFX 24.0.1 (controls and media) and JUnit 5.11.4 are downloaded by Maven

## How to run

In IntelliJ: open the Maven tool window and run **Plugins > javafx > javafx:run**, or run `Main`.

From a terminal in the project folder:

```bash
mvn javafx:run
mvn test
```

Run it from the project folder, because the game reads `data/cards.csv` and writes `run_history.txt` there.

## How to play

1. **Start** plays three opening story slides (click to show the whole page, Esc to skip).
2. Choose a character. Each one bends one rule:

| Class | HP | Mana per turn | Cards per turn | Ability |
| --- | --- | --- | --- | --- |
| Knight | 66 | 3 | 3 | Plate Armour: starts every turn with 3 block |
| Sorcerer | 62 | 4 | 3 | Arcane Font: 1 extra mana every turn |
| Thief | 60 | 3 | 4 | Quick Hands: 1 extra card every turn |

3. On the map, click one of the rooms the arrows point to. Skulls are fights, the one health room on each map heals 30% of your hp, and the crowned skull at the top is the boss. Rooms further ahead stay hidden.
4. In a fight you get 3 random cards from your deck every turn. Play as many as your mana allows. The turn ends by itself when no card in your hand can be played, or press **end turn** to stop early.
5. Block only lasts until your next turn. Enemies also guard (their block lasts through your next turn) and rage (their attacks hit harder for the rest of the fight).
6. Unique cards can only be used 2 times in each fight. The card shows how many uses are left.
7. Win the boss fight to win the run. Every finished run is saved to `run_history.txt`; the You Won / You Died screen shows the totals and the latest 5 runs in the top right corner.

![Map](docs/screenshots/map.png)

### Controls

| Input | Action |
| --- | --- |
| Mouse | Buttons, sliders, characters, map rooms, cards |
| Deck (bottom right) | Shows the whole deck of your character |
| Space | End turn |
| Esc | Pause menu on the map and in fights (resume, settings, main menu, exit); back on the other screens |

## Cards

Every card lives in `data/cards.csv`, so the balance can be changed without touching the code:

```text
owner,kind,name,cost,power,extra,copies,uses,picture
Knight,attack,Attack,2,14,0,3,0,KnightAttack
Knight,bash,Shield Bash,1,0,0,1,2,ShieldBash
```

| Column | Meaning |
| --- | --- |
| owner | Knight, Sorcerer or Thief |
| kind | `attack` deal damage, `block` gain block, `mana` gain mana, `bash` deal damage equal to your block, `fortify` double your block, `drain` deal damage and heal |
| cost | mana cost |
| power / extra | damage, block or mana; extra is the heal of a drain card |
| copies | how many go into the deck |
| uses | 0 for common cards, 2 for unique cards (uses per fight) |
| picture | name of the card picture in `art/cards` |

A broken line stops the game with a message that names the line number (`CardFileException`).

| Knight | Sorcerer | Thief |
| --- | --- | --- |
| 3 Attack (2 mana, 14 damage) | 2 Attack (2 mana, 11 damage) | 5 Attack (1 mana, 6 damage) |
| 3 Block (1 mana, 6 block) | 2 Block (1 mana, 8 block) | 1 Block (1 mana, 8 block) |
| Shield Bash (1 mana, damage = block) | 2 Mana (0 mana, +2 mana) | Backstab (2 mana, 13 damage) |
| Hold the Line (1 mana, double block) | Hex Storm (4 mana, 22 damage) | Pickpocket (0 mana, 4 damage, heal 4) |
| | Soul Drain (2 mana, 9 damage, heal 6) | |

![Deck view](docs/screenshots/deck.png)

I balanced the numbers with a small simulation of the rules. A normal fight takes 4 to 6 turns and costs about 9 to 11 hp, and the Heretic-Lord (125 hp) guards and rages too, so the boss is only beatable if you play the fights before it well.

## Project structure

```text
src/main/java/theforgotten/
  app/            Main, GameLoop (AnimationTimer), Keyboard, Mouse
  model/card/     Card (abstract) and its kinds, CardLibrary reads cards.csv, CardFileException
  model/fight/    Fighter (abstract), Hero (abstract), Knight, Sorcerer, Thief, Enemy, Intent, Bestiary, Fight
  model/run/      Run, RunMap, MapNode: one climb from the start to the boss
  model/history/  RunResult, RunHistory, HistoryLoader, HistorySaver: saved runs and the background threads
  model/          Settings
  state/          One class per screen, all implementing GameState, switched by GameStateMachine
  sound/          Sound: music loops (MediaPlayer) and sound effects (AudioClip), volume from Settings
  view/           Painters that draw the game but never change it (Art, Layer, CardArt, FightScene, ManaFlask, EmberField ...)
src/main/resources/art/   My drawings (Clip Studio Paint, 1600x1200 layers)
src/main/resources/sound/ Music and sound effects (mp3)
src/main/resources/fonts/ Grenze Gotisch
src/test/java/            JUnit 5 tests
data/cards.csv            Every card in the game
```

The model never imports JavaFX, so the rules can be tested without opening a window. The states read the model and call the view classes to draw it.

## Course topics in the code

| Topic | Where |
| --- | --- |
| Classes and objects, encapsulation | every model class keeps its fields private, e.g. `Fighter`, `Fight`, `Run` |
| Inheritance and polymorphism | `Card` -> `AttackCard`, `BlockCard`, `ManaCard` ...; `Fighter` -> `Hero` -> `Knight`, `Sorcerer`, `Thief`; `Fighter` -> `Enemy`. `Fight` calls `card.play(this)` without knowing the kind |
| Abstract classes and interfaces | `Card`, `Fighter` and `Hero` are abstract; `GameState` is an interface with a default `enter()` method |
| Collections | `ArrayList` decks and hands, `HashMap` for the uses left of unique cards and for card pictures |
| Input/output and exceptions | `CardLibrary` reads the csv with a `BufferedReader` and throws the checked `CardFileException`; `RunHistory` reads and appends `run_history.txt` |
| Concurrency | `HistoryLoader` reads old runs on a background thread when the game starts; `HistorySaver` writes each finished run on its own thread so the game never waits for the disk. `RunHistory` methods are `synchronized` because these threads and the JavaFX thread use the same list and file |
| GUI with JavaFX | `Canvas` + `GraphicsContext`, an `AnimationTimer` loop, mouse and keyboard events, a state machine for the screens |

## Tests

`mvn test` runs 32 JUnit tests: the fight rules (mana, block reset, random hands, unique card uses, rage), the card file and its error line, the map, the state machine, the opening slides, the embers and the run history (saving, loading, a broken line, and two threads adding at the same time).

![Fight](docs/screenshots/fight.png)

## Art

All art is drawn by me in Clip Studio Paint: the main menu, settings, character select, opening slides, map, fight scenes for the Heretic and the Heretic-Lord, the cards, the You Won and You Died screens and the mouse cursor. Every layer is a full 1600x1200 PNG, so positions in the code are pixels on my canvas. Each layer is loaded once at screen size and cut to its visible pixels, which keeps the game at 60 fps. The animations are kept small: embers rise behind the menus and fights, characters and cards light up under the mouse, the scythe swings at the screen with a red flash when the enemy attacks, the enemy brightens when hit, and screens fade through black.

## Sound

The menus and the map share one music loop, character select and fights have their own, and the You Won / You Died screens play their own sound. Buttons, map rooms, every card kind (sword, spell, block, mana), the enemy entering, the scythe hit and healing have sound effects. Cards that attack and heal (Soul Drain, Pickpocket) play the attack and the heal sound together. The three sliders in Settings set the overall, music and effects volume. The music is from Dark Souls (FromSoftware, 2011). It is used only for this non-commercial university project and belongs to its owners.

Text uses Grenze Gotisch (SIL Open Font License, `src/main/resources/fonts/OFL.txt`).

![You died](docs/screenshots/died.png)

## Development log

| Milestone | Date | Summary |
| --- | --- | --- |
| M0 | 2026-12-06 | Project setup, game loop, candle-light prototype |
| M1 | 2026-12-06 | Flame meter, light levels, state machine |
| M2 | 2026-12-11 | Code clean-up, walkable room with walls |
| M3 | 2026-12-11 | Run map, doors and hunting enemies (replaced in M4) |
| M4 | 2026-12-14 | Map screen instead of walking, card combat, cards.csv, three characters |
| M4b-e | 2026-12-15 | Renamed to The Forgotten; my menu, settings, select and map art, embers, fades, cursor, font, elite rooms removed |
| M4f | 2026-12-15 | Opening story slides, map hero panel and health bar |
| M5 | 2026-12-15/16 | Flame mechanic removed for a clearer mana game, fixed 8-card decks, health room, pause menu, my fight scenes with animations, my card art, 3 random cards per turn, unique cards with 2 uses |
| M6 | 2026-12-16 | Rebalanced so enemies are a threat, deck view, You Won / You Died screens, run history saved on background threads, README |
| M6b | 2026-12-16 | Longer fights (enemies guard and rage more, more hp), music and sound effects |
