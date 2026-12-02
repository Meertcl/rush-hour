package rushhour.model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * The game state: a rows x cols grid with vehicles on it. A board never changes;
 * {@link #apply} gives back a new board.
 */
public final class Board {
    public static final char EMPTY = '.';

    private final int rows;
    private final int cols;
    private final List<Vehicle> vehicles;
    private final Map<Player, Side> exits = new EnumMap<>(Player.class);
    private final char[][] grid;

    public Board(int rows, int cols, List<Vehicle> vehicles, Side humanExit, Side machineExit) {
        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("The board needs at least 1 row and 1 column");
        }
        this.rows = rows;
        this.cols = cols;
        this.vehicles = Collections.unmodifiableList(new ArrayList<>(vehicles));
        exits.put(Player.HUMAN, humanExit);
        exits.put(Player.MACHINE, machineExit);

        checkVehicles();
        grid = new char[rows][cols];
        for (char[] line : grid) {
            Arrays.fill(line, EMPTY);
        }
        placeVehicles();
    }

    private void checkVehicles() {
        Set<Character> ids = new HashSet<>();
        for (Vehicle v : vehicles) {
            if (v.getLength() < 1) {
                throw new IllegalArgumentException("Vehicle " + v.getId() + " has no length");
            }
            if (!ids.add(v.getId())) {
                throw new IllegalArgumentException("Vehicle " + v.getId() + " appears twice");
            }
        }
        for (Player player : Player.values()) {
            if (!ids.contains(player.heroId())) {
                throw new IllegalArgumentException("The hero car " + player.heroId() + " is missing");
            }
            Side side = exits.get(player);
            if (side == null) {
                throw new IllegalArgumentException("Hero " + player.heroId() + " has no exit");
            }
            if (heroOf(player).isHorizontal() != side.isHorizontal()) {
                throw new IllegalArgumentException(
                        "The exit of " + player.heroId() + " must be in the direction of the car");
            }
        }
    }

    private void placeVehicles() {
        for (Vehicle v : vehicles) {
            if (v.isOut()) {
                continue;
            }
            for (int i = 0; i < v.getLength(); i++) {
                int r = v.cellRow(i);
                int c = v.cellCol(i);
                if (r < 0 || r >= rows || c < 0 || c >= cols) {
                    throw new IllegalArgumentException("Vehicle " + v.getId() + " does not fit on the board");
                }
                if (grid[r][c] != EMPTY) {
                    throw new IllegalArgumentException(
                            "Vehicles " + grid[r][c] + " and " + v.getId() + " overlap");
                }
                grid[r][c] = v.getId();
            }
        }
    }

    public int getRows() {
        return rows;
    }

    public int getCols() {
        return cols;
    }

    public List<Vehicle> getVehicles() {
        return vehicles;
    }

    public Optional<Vehicle> vehicle(char id) {
        for (Vehicle v : vehicles) {
            if (v.getId() == id) {
                return Optional.of(v);
            }
        }
        return Optional.empty();
    }

    public Vehicle heroOf(Player player) {
        return vehicle(player.heroId()).get();
    }

    public Side exitOf(Player player) {
        return exits.get(player);
    }

    /** The id of the vehicle on this cell, or {@link #EMPTY}. */
    public char cellAt(int row, int col) {
        return grid[row][col];
    }

    public boolean hasWon(Player player) {
        return heroOf(player).isOut();
    }

    /** Number of free cells right behind (step = -1) or in front of (step = 1) the vehicle. */
    private int freeCells(Vehicle v, int step) {
        int r = v.getRow();
        int c = v.getCol();
        if (v.isHorizontal()) {
            c = step > 0 ? v.getCol() + v.getLength() : v.getCol() - 1;
        } else {
            r = step > 0 ? v.getRow() + v.getLength() : v.getRow() - 1;
        }
        int count = 0;
        while (r >= 0 && r < rows && c >= 0 && c < cols && grid[r][c] == EMPTY) {
            count++;
            if (v.isHorizontal()) {
                c += step;
            } else {
                r += step;
            }
        }
        return count;
    }

    /** Number of cells between the vehicle and the edge of the board in that direction. */
    private int cellsToEdge(Vehicle v, int step) {
        if (v.isHorizontal()) {
            return step > 0 ? cols - (v.getCol() + v.getLength()) : v.getCol();
        }
        return step > 0 ? rows - (v.getRow() + v.getLength()) : v.getRow();
    }

    /**
     * All moves the player may make. Any vehicle can be slid along its axis over any number
     * of free cells, but only the player's own hero car can leave the board, and only
     * through its own exit.
     */
    public List<Move> legalMoves(Player player) {
        List<Move> moves = new ArrayList<>();
        for (Vehicle v : vehicles) {
            if (v.isOut()) {
                continue;
            }
            int back = freeCells(v, -1);
            int forward = freeCells(v, 1);
            for (int d = 1; d <= back; d++) {
                moves.add(Move.slide(v.getId(), -d));
            }
            for (int d = 1; d <= forward; d++) {
                moves.add(Move.slide(v.getId(), d));
            }
            if (v.getId() == player.heroId()) {
                int step = exitOf(player).step();
                if (freeCells(v, step) == cellsToEdge(v, step)) {
                    moves.add(Move.exit(v.getId()));
                }
            }
        }
        return moves;
    }

    public boolean isLegal(Move move, Player player) {
        return legalMoves(player).contains(move);
    }

    /** Plays the move and returns the new board. This board stays as it is. */
    public Board apply(Move move, Player player) {
        if (!isLegal(move, player)) {
            throw new IllegalArgumentException("Illegal move: " + move);
        }
        return slide(move);
    }

    /** Every board the player can reach in one turn, one for each legal move. */
    public List<Successor> successors(Player player) {
        List<Successor> result = new ArrayList<>();
        for (Move move : legalMoves(player)) {
            result.add(new Successor(move, slide(move)));
        }
        return result;
    }

    private Board slide(Move move) {
        List<Vehicle> next = new ArrayList<>();
        for (Vehicle v : vehicles) {
            if (v.getId() != move.getVehicleId()) {
                next.add(v);
            } else if (move.isExit()) {
                next.add(v.leftBoard());
            } else {
                next.add(v.moved(move.getDistance()));
            }
        }
        return new Board(rows, cols, next, exitOf(Player.HUMAN), exitOf(Player.MACHINE));
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Board)) {
            return false;
        }
        Board b = (Board) other;
        return rows == b.rows && cols == b.cols && exits.equals(b.exits)
                && new HashSet<>(vehicles).equals(new HashSet<>(b.vehicles));
    }

    @Override
    public int hashCode() {
        return 31 * (31 * rows + cols) + new HashSet<>(vehicles).hashCode();
    }
}
