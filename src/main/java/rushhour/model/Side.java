package rushhour.model;

import java.util.Locale;

public enum Side {
    LEFT, RIGHT, UP, DOWN;

    public boolean isHorizontal() {
        return this == LEFT || this == RIGHT;
    }

    // 1 = right/down, -1 = left/up
    public int step() {
        return (this == RIGHT || this == DOWN) ? 1 : -1;
    }

    public static Side parse(String text) {
        try {
            return valueOf(text.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown exit side: " + text);
        }
    }

    @Override
    public String toString() {
        return name().toLowerCase(Locale.ROOT);
    }
}
