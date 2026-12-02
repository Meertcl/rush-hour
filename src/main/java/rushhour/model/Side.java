package rushhour.model;

/** A side of the board, used for the exit of a hero car. */
public enum Side {
    LEFT, RIGHT, UP, DOWN;

    public boolean isHorizontal() {
        return this == LEFT || this == RIGHT;
    }

    /** +1 means towards higher column / row numbers, -1 towards lower ones. */
    public int step() {
        return (this == RIGHT || this == DOWN) ? 1 : -1;
    }

    public static Side parse(String text) {
        try {
            return valueOf(text.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Unknown exit side: " + text);
        }
    }

    @Override
    public String toString() {
        return name().toLowerCase();
    }
}
