package rushhour.game;

import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** Observer of a {@link Game}. Override only the events you care about. */
public interface GameListener {

    default void gameStarted(Board board) {
    }

    default void turnStarted(Player player, Board board) {
    }

    default void moved(Player player, Move move, Board board) {
    }

    /** The player has no legal move and the turn goes to the opponent. */
    default void passed(Player player) {
    }

    /** The game ended. The winner is empty if nobody could move any more. */
    default void gameFinished(Optional<Player> winner, Board board) {
    }

    /** A player stopped the game before the end. */
    default void gameStopped() {
    }
}
