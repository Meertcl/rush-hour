package rushhour.model;

import java.util.Objects;

/** A vehicle with a fixed direction. Objects of this class never change. */
public final class Vehicle {
    private final char id;
    private final int row;          // top-left cell, 0-based
    private final int col;
    private final int length;
    private final boolean horizontal;
    private final boolean out;      // true once a hero car has left the board

    public Vehicle(char id, int row, int col, int length, boolean horizontal) {
        this(id, row, col, length, horizontal, false);
    }

    public Vehicle(char id, int row, int col, int length, boolean horizontal, boolean out) {
        this.id = id;
        this.row = row;
        this.col = col;
        this.length = length;
        this.horizontal = horizontal;
        this.out = out;
    }

    public char getId() {
        return id;
    }

    public int getRow() {
        return row;
    }

    public int getCol() {
        return col;
    }

    public int getLength() {
        return length;
    }

    public boolean isHorizontal() {
        return horizontal;
    }

    public boolean isOut() {
        return out;
    }

    /** Positive distance = right / down, negative = left / up. */
    public Vehicle moved(int distance) {
        if (horizontal) {
            return new Vehicle(id, row, col + distance, length, true, out);
        }
        return new Vehicle(id, row + distance, col, length, false, out);
    }

    public Vehicle leftBoard() {
        return new Vehicle(id, row, col, length, horizontal, true);
    }

    /** Row of the i-th cell of the vehicle (i = 0 .. length - 1). */
    public int cellRow(int i) {
        return horizontal ? row : row + i;
    }

    public int cellCol(int i) {
        return horizontal ? col + i : col;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Vehicle)) {
            return false;
        }
        Vehicle v = (Vehicle) other;
        return id == v.id && row == v.row && col == v.col && length == v.length
                && horizontal == v.horizontal && out == v.out;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, row, col, length, horizontal, out);
    }

    @Override
    public String toString() {
        return id + "@" + (char) ('a' + col) + (row + 1) + (horizontal ? "H" : "V") + length + (out ? " (out)" : "");
    }
}
