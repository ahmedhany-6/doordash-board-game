DoorDash Board Game
A full Java/JavaFX board game engine themed around Monsters Inc. — two players (a Scarer and a Laugher) race across a 100-cell zigzag board, collecting energy from children's doors, navigating a shared card deck, monster powerups, and status effects to reach 1000 energy while landing on cell 99.

~13,000 lines of code · 40 classes · Java · JavaFX
Gameplay
Every turn, a player rolls a die and moves across cells that trigger different effects while managing a shared card deck, status effects, and monster-specific powerups.
Board & Cells
The 10×10 snake-layout board contains 6 cell types:

Door Cells — award energy based on role
Card Cells — draw from a shared 25-card deck
Monster Cells — trigger energy/position swaps
Conveyor Belts — push forward or backward
Contamination Socks — penalize with energy loss
Normal Cells
Monsters & Powerups
8 playable monsters across 4 types, each with an active powerup costing 200 energy:

Dasher — gains momentum
Dynamo — generates bonus energy
Multitasker — performs multiple effects
Schemer — redirects opponent effects
Card System
25-card weighted deck across 5 categories: Position Swap, Energy Steal (50 or 100), Shield (blocks next negative effect), Confusion (swaps roles for 2–3 turns), and Start Over (resets position). Deck reshuffles automatically when empty.
Status Effects
Shield, Confusion (role reversal), and Frozen (skip turn) states are tracked per player each turn.
GUI & Animations
Built entirely in JavaFX:

Animated board with hover glows and idle token bobbing
Dice shake and bounce animation
Dual player HUD with live energy bars and status chips
Typewriter event log
3D card flip overlay
Screen flash on damage, confusion tint, ambient particles
Turn banners and win celebration effects
Background music and SFX via a custom AudioManager
Architecture
Clean MVC separation:

game.engine — pure Java game logic
game.gui — JavaFX presentation layer
GameController — bridges engine and GUI

Board, monsters, and cards are fully CSV-driven (no hardcoded game data).
Tech Stack
Java · JavaFX · OOP · MVC · CSV Data Loading · Game State Management · JUnit
How to Run
Requirements: JDK 8 with bundled JavaFX (e.g. Liberica JDK 8 Full, or Oracle JDK 8).

# clone the repo

git clone https://github.com/ahmedhany-6/doordash-board-game.git

cd doordash-board-game

Option 1 — IDE (recommended) Open the project in an IDE with Java support (e.g. VS Code / Cursor with the Extension Pack for Java), open GameApp.java, and click Run.

Option 2 — Command line

javac -d out src/game/**/*.java

java -cp "out;lib/jfxrt.jar" game.gui.GameApp

(On macOS/Linux, replace ; with : in the classpath.)

Note: this project uses the JDK 8 bundled-JavaFX approach. If you're on JDK 11+, JavaFX ships separately — use a JavaFX SDK and run with --module-path <path-to-javafx-sdk>/lib --add-modules javafx.controls,javafx.fxml instead.

