# Rush Hour - two player version

Console game. You play with car A, the computer plays with car B.
Each car has its own exit. You move first.

## Run

```
mvn test
mvn -q compile exec:java
mvn -q compile exec:java -Dexec.args="levels/small.txt"
mvn -q compile exec:java -Dexec.args="--load <name>"
```

## Commands in the game

- `C 2` moves vehicle C by 2 (right/down), `C -2` moves it back (left/up)
- `A out` drives your car out when the way to the exit is free
- `save <name>` saves the board into the database, `list` shows saved boards
- `help`, `quit`

## Rules

- You can move any vehicle (also the other player's car), as far as there is space.
- Only you can drive A out, only through A's exit. Same for B.
- The computer makes a list of every board it can reach in one move and picks one randomly.
- Whoever gets their car out first wins. If a player cannot move, they skip their turn.

## Level file

```
size 6 12
vehicle A a3 2 H
vehicle B k4 2 H
exit A RIGHT
exit B LEFT
```

`vehicle <name> <top-left cell> <length> <H or V>`. If there is no file or it is wrong,
the default board is used.

## Database

SQLite file `rushhour.db` with two tables: `boards` and `vehicles`.

## Design patterns

- Strategy: `MoveStrategy` -> `ConsoleMoveStrategy` (human), `RandomMoveStrategy` (computer)
- Observer: `Game` sends events to `GameListener`s, `ConsoleView` prints them
- Repository: `BoardRepository` -> `JdbcBoardRepository`, `InMemoryBoardRepository`
