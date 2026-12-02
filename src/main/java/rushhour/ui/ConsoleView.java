package rushhour.ui;

import java.io.PrintStream;
import java.util.Optional;
import rushhour.game.GameListener;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Side;
import rushhour.model.Vehicle;

/** Shows the game in the console. It listens to the game and prints what happens. */
public class ConsoleView implements GameListener {
    private final PrintStream out;

    public ConsoleView(PrintStream out) {
        this.out = out;
    }

    @Override
    public void gameStarted(Board board) {
        out.println("Rush Hour: you are A, the machine is B. You move first.");
        out.println("Your exit: " + describeExit(board, Player.HUMAN));
        out.println("Machine exit: " + describeExit(board, Player.MACHINE));
        out.println("Type help to see the commands.");
    }

    @Override
    public void turnStarted(Player player, Board board) {
        if (player == Player.HUMAN) {
            out.println();
            out.print(BoardRenderer.render(board));
        }
    }

    @Override
    public void moved(Player player, Move move, Board board) {
        if (player == Player.MACHINE) {
            out.println("Machine plays: " + move);
        }
    }

    @Override
    public void passed(Player player) {
        out.println((player == Player.HUMAN ? "You have" : "The machine has") + " no moves and passes.");
    }

    @Override
    public void gameFinished(Optional<Player> winner, Board board) {
        out.println();
        out.print(BoardRenderer.render(board));
        if (!winner.isPresent()) {
            out.println("Nobody can move. Draw.");
        } else if (winner.get() == Player.HUMAN) {
            out.println("You win!");
        } else {
            out.println("The machine wins.");
        }
    }

    @Override
    public void gameStopped() {
        out.println("Game stopped.");
    }

    private String describeExit(Board board, Player player) {
        Vehicle hero = board.heroOf(player);
        Side side = board.exitOf(player);
        if (hero.isHorizontal()) {
            return side + " edge of row " + (hero.getRow() + 1);
        }
        return (side == Side.UP ? "top" : "bottom") + " edge of column " + (char) ('a' + hero.getCol());
    }
}
