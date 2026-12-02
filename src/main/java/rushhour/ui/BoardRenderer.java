package rushhour.ui;

import java.util.Arrays;
import rushhour.model.Board;
import rushhour.model.Player;
import rushhour.model.Side;
import rushhour.model.Vehicle;

/**
 * Draws a board as text. The exit of each hero car is marked on the frame
 * with &lt; &gt; ^ or v.
 */
public final class BoardRenderer {

    private BoardRenderer() {
    }

    public static String render(Board board) {
        int cols = board.getCols();
        StringBuilder sb = new StringBuilder();

        sb.append("    ");
        for (int c = 0; c < cols; c++) {
            sb.append((char) ('a' + c)).append(' ');
        }
        sb.append('\n');
        sb.append(border(board, Side.UP));

        for (int r = 0; r < board.getRows(); r++) {
            char left = '|';
            char right = '|';
            for (Player player : Player.values()) {
                Vehicle hero = board.heroOf(player);
                if (hero.isHorizontal() && hero.getRow() == r) {
                    if (board.exitOf(player) == Side.LEFT) {
                        left = '<';
                    } else {
                        right = '>';
                    }
                }
            }
            sb.append(String.format("%2d ", r + 1)).append(left);
            for (int c = 0; c < cols; c++) {
                sb.append(board.cellAt(r, c)).append(' ');
            }
            sb.append(right).append('\n');
        }

        sb.append(border(board, Side.DOWN));
        return sb.toString();
    }

    /** The top or bottom line of the frame. */
    private static String border(Board board, Side side) {
        int cols = board.getCols();
        char[] line = new char[5 + 2 * cols];
        Arrays.fill(line, ' ');
        for (int i = 4; i < 4 + 2 * cols; i++) {
            line[i] = '-';
        }
        line[3] = '+';
        line[4 + 2 * cols] = '+';
        for (Player player : Player.values()) {
            Vehicle hero = board.heroOf(player);
            if (!hero.isHorizontal() && board.exitOf(player) == side) {
                line[4 + 2 * hero.getCol()] = side == Side.UP ? '^' : 'v';
            }
        }
        return new String(line) + "\n";
    }
}
