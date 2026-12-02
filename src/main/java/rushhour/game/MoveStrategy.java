package rushhour.game;

import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** Decides which move a player makes. Different players use different strategies. */
public interface MoveStrategy {

    /**
     * Chooses a legal move.
     *
     * @return the move, or empty if the player wants to stop the game
     */
    Optional<Move> chooseMove(Board board, Player player);
}
