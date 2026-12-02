package rushhour.game;

import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

// observer pattern, Game calls these methods
public interface GameListener {

    default void gameStarted(Board board) {
    }

    default void turnStarted(Player player, Board board) {
    }

    default void moved(Player player, Move move, Board board) {
    }

    // player could not move
    default void passed(Player player) {
    }

    // winner is empty if it is a draw
    default void gameFinished(Optional<Player> winner, Board board) {
    }

    default void gameStopped() {
    }
}
