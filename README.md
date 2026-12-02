# Two-player Rush Hour

Console version of two-player Rush Hour on an N x M board. The human (car `A`) plays
against the machine (car `B`). Both cars have their own exit. The human moves first.

## Build and run

Needs Java 17 and Maven.

```
mvn test                                   # run the tests
mvn -q compile exec:java                   # play the default 6 x 12 board
mvn -q compile exec:java -Dexec.args="levels/small.txt"     # play a level file
mvn -q compile exec:java -Dexec.args="--load mygame"        # play a board saved in the database
```

## How to play

Type `help` in the game. A vehicle is moved with `<id> <n>`, for example `C 2`.
A positive number moves right or down, a negative one left or up. `A out` takes your
car off the board when the way to your exit is free. `save <name>` stores the board in
the database, `list` shows the saved names.

## Rules as implemented

- Any vehicle (own hero car, the opponent's hero car, or a neutral vehicle) can be slid
  along its axis over any number of free cells. No jumping, no overlap, no leaving the grid.
- A hero car leaves the board with one move (`A out`). The cells between the car and its
  exit edge must be free. Only the owner can take a hero car out, and only through its own exit.
- The machine builds every board it can reach in one turn and picks one with uniform probability.
- The first player who takes the hero car out wins.
- A player who cannot move passes. If nobody can move, the game is a draw.
- Hero cars may be on different rows or even different axes (`levels/mixed.txt`).

## Level files

```
# comment
size 6 12                  # rows, columns (at most 99 x 26)
vehicle A a3 2 H           # id, top-left cell (column letter + row number), length, H or V
vehicle B k4 2 H
exit A RIGHT               # LEFT, RIGHT, UP or DOWN, must match the car's direction
exit B LEFT
```

Without a file, or with a file that cannot be read, the program uses a built-in board.

## Database

Boards are saved in SQLite (`rushhour.db`, created in the working directory) with two tables:
`boards` (name, size, exits) and `vehicles` (one row per vehicle, linked by the board name).
If the database cannot be opened, the game still runs and keeps saved boards in memory.

## Structure

| Package | Content |
|---|---|
| `rushhour.model` | `Board`, `Vehicle`, `Move`, `Player`, `Side`: the rules, no input or output |
| `rushhour.io` | `LevelLoader`: reads level files and holds the default board |
| `rushhour.game` | `Game` (turns, winner), move strategies, `GameListener` |
| `rushhour.ui` | console input (`ConsoleMoveStrategy`), output (`ConsoleView`, `BoardRenderer`) |
| `rushhour.db` | `BoardRepository` with a JDBC and an in-memory implementation |

## Design patterns

| Pattern | Where |
|---|---|
| Strategy | `MoveStrategy` with `ConsoleMoveStrategy` (human) and `RandomMoveStrategy` (machine). `Game` does not know how a move is chosen. |
| Observer | `Game` notifies its `GameListener`s. `ConsoleView` is one listener and prints what happens. |
| Repository | `BoardRepository` hides where boards are stored: `JdbcBoardRepository` (SQLite) and `InMemoryBoardRepository`. |

## Tests

JUnit 4. `BoardTest` and `BoardValidationTest` cover the rules, `RandomPlayTest` plays
many random games and checks the invariants, `GameTest` uses scripted strategies for turn
order, winning, passing and draws, `RandomMoveStrategyTest` checks that the machine picks
uniformly, `BoardRepositoryContract` runs the same tests on both repositories.
