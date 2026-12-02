package rushhour.io;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import rushhour.model.Board;
import rushhour.model.Side;
import rushhour.model.Vehicle;

/**
 * Reads a board from a text file. Example:
 * <pre>
 * # comment
 * size 6 12
 * vehicle A a3 2 H
 * exit A RIGHT
 * </pre>
 */
public final class LevelLoader {
    public static final int MAX_ROWS = 99;
    public static final int MAX_COLS = 26;

    /** Used when no valid level file is given. */
    private static final String[] DEFAULT_LEVEL = {
        "size 6 12",
        "vehicle A a3 2 H",
        "vehicle B k4 2 H",
        "vehicle C c1 3 V",
        "vehicle D j4 3 V",
        "vehicle E e2 2 V",
        "vehicle F h4 2 V",
        "vehicle G d5 3 H",
        "vehicle H g2 3 H",
        "vehicle I a5 2 H",
        "vehicle J k2 2 H",
        "vehicle K f3 2 V",
        "vehicle L g3 2 V",
        "exit A RIGHT",
        "exit B LEFT"
    };

    private LevelLoader() {
    }

    public static Board defaultBoard() {
        return parse(Arrays.asList(DEFAULT_LEVEL));
    }

    public static Board load(Path file) throws IOException {
        return parse(Files.readAllLines(file));
    }

    /** @throws IllegalArgumentException if the text is not a valid board */
    public static Board parse(List<String> lines) {
        int rows = 0;
        int cols = 0;
        List<Vehicle> vehicles = new ArrayList<>();
        Side exitA = null;
        Side exitB = null;

        for (String raw : lines) {
            String line = raw;
            int hash = line.indexOf('#');
            if (hash >= 0) {
                line = line.substring(0, hash);
            }
            line = line.trim();
            if (line.isEmpty()) {
                continue;
            }
            String[] p = line.split("\\s+");
            String key = p[0].toLowerCase();

            if (key.equals("size") && p.length == 3) {
                rows = parseNumber(p[1]);
                cols = parseNumber(p[2]);
            } else if (key.equals("vehicle") && p.length == 5) {
                vehicles.add(parseVehicle(p));
            } else if (key.equals("exit") && p.length == 3) {
                Side side = Side.parse(p[2]);
                if (p[1].equalsIgnoreCase("A")) {
                    exitA = side;
                } else if (p[1].equalsIgnoreCase("B")) {
                    exitB = side;
                } else {
                    throw new IllegalArgumentException("Only A and B have exits: " + line);
                }
            } else {
                throw new IllegalArgumentException("Cannot read line: " + line);
            }
        }

        if (rows < 1 || cols < 1) {
            throw new IllegalArgumentException("Missing or wrong size line");
        }
        if (rows > MAX_ROWS || cols > MAX_COLS) {
            throw new IllegalArgumentException(
                    "The board can have at most " + MAX_ROWS + " rows and " + MAX_COLS + " columns");
        }
        return new Board(rows, cols, vehicles, exitA, exitB);
    }

    private static int parseNumber(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Not a number: " + text);
        }
    }

    /** vehicle &lt;id&gt; &lt;cell&gt; &lt;length&gt; &lt;H|V&gt; */
    private static Vehicle parseVehicle(String[] p) {
        if (p[1].length() != 1 || !Character.isLetterOrDigit(p[1].charAt(0))) {
            throw new IllegalArgumentException("Vehicle id must be one letter or digit: " + p[1]);
        }
        char id = Character.toUpperCase(p[1].charAt(0));

        char letter = Character.toLowerCase(p[2].charAt(0));
        if (letter < 'a' || letter > 'z') {
            throw new IllegalArgumentException("Bad cell: " + p[2]);
        }
        int col = letter - 'a';
        int row = parseNumber(p[2].substring(1)) - 1;
        int length = parseNumber(p[3]);

        boolean horizontal;
        if (p[4].equalsIgnoreCase("H")) {
            horizontal = true;
        } else if (p[4].equalsIgnoreCase("V")) {
            horizontal = false;
        } else {
            throw new IllegalArgumentException("Direction must be H or V: " + p[4]);
        }
        return new Vehicle(id, row, col, length, horizontal);
    }
}
