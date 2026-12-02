package rushhour.game;

import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** Plays the given moves one after the other. When they run out the player stops the game. */
class ScriptedStrategy implements MoveStrategy {
    private final Deque<Move> moves = new ArrayDeque<>();
    private int asked;

    ScriptedStrategy(Move... moves) {
        this.moves.addAll(Arrays.asList(moves));
    }

    int timesAsked() {
        return asked;
    }

    @Override
    public Optional<Move> chooseMove(Board board, Player player) {
        asked++;
        return Optional.ofNullable(moves.pollFirst());
    }
}
