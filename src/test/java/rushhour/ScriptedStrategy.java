package rushhour;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Optional;
import rushhour.game.MoveStrategy;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

// test player that plays the given moves, then quits
public class ScriptedStrategy implements MoveStrategy {
    private final Deque<Move> moves = new ArrayDeque<>();
    private int asked;

    public ScriptedStrategy(Move... moves) {
        this.moves.addAll(Arrays.asList(moves));
    }

    public int timesAsked() {
        return asked;
    }

    @Override
    public Optional<Move> chooseMove(Board board, Player player) {
        asked++;
        return Optional.ofNullable(moves.pollFirst());
    }
}
