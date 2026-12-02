package rushhour.game;

import java.util.List;
import java.util.Optional;
import java.util.Random;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Successor;

/**
 * The machine opponent: it generates every board reachable in one turn and picks
 * one of them with uniform probability.
 */
public class RandomMoveStrategy implements MoveStrategy {
    private final Random random;

    public RandomMoveStrategy(Random random) {
        this.random = random;
    }

    @Override
    public Optional<Move> chooseMove(Board board, Player player) {
        List<Successor> states = board.successors(player);
        if (states.isEmpty()) {
            return Optional.empty();
        }
        Successor chosen = states.get(random.nextInt(states.size()));
        return Optional.of(chosen.getMove());
    }
}
