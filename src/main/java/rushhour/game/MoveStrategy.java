package rushhour.game;

import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

// strategy pattern: human and machine choose moves differently
public interface MoveStrategy {

    // empty = player quits
    Optional<Move> chooseMove(Board board, Player player);
}
