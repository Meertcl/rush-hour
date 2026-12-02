package rushhour.game;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** Turn order, the current board and the winner. The human player moves first. */
public class Game {
    private Board board;
    private Player current = Player.HUMAN;
    private Player winner;
    private boolean over;
    private final Map<Player, MoveStrategy> strategies = new EnumMap<>(Player.class);
    private final List<GameListener> listeners = new ArrayList<>();

    public Game(Board board, MoveStrategy humanStrategy, MoveStrategy machineStrategy) {
        this.board = board;
        strategies.put(Player.HUMAN, humanStrategy);
        strategies.put(Player.MACHINE, machineStrategy);
    }

    public void addListener(GameListener listener) {
        listeners.add(listener);
    }

    public Board getBoard() {
        return board;
    }

    public Player getCurrentPlayer() {
        return current;
    }

    public boolean isOver() {
        return over;
    }

    public Optional<Player> getWinner() {
        return Optional.ofNullable(winner);
    }

    /** Plays turn after turn until the game is over. */
    public void play() {
        for (GameListener l : listeners) {
            l.gameStarted(board);
        }
        while (!over) {
            playTurn();
        }
    }

    /** Plays one turn of the current player. */
    public void playTurn() {
        if (over) {
            throw new IllegalStateException("The game is already over");
        }
        if (board.legalMoves(current).isEmpty()) {
            handleNoMoves();
            return;
        }

        for (GameListener l : listeners) {
            l.turnStarted(current, board);
        }
        Optional<Move> choice = strategies.get(current).chooseMove(board, current);
        if (!choice.isPresent()) {
            over = true;
            for (GameListener l : listeners) {
                l.gameStopped();
            }
            return;
        }

        Move move = choice.get();
        Player mover = current;
        board = board.apply(move, mover);
        for (GameListener l : listeners) {
            l.moved(mover, move, board);
        }

        if (board.hasWon(mover)) {
            winner = mover;
            finish();
        } else {
            current = mover.opponent();
        }
    }

    private void handleNoMoves() {
        if (board.legalMoves(current.opponent()).isEmpty()) {
            finish();
            return;
        }
        Player skipped = current;
        current = current.opponent();
        for (GameListener l : listeners) {
            l.passed(skipped);
        }
    }

    private void finish() {
        over = true;
        for (GameListener l : listeners) {
            l.gameFinished(getWinner(), board);
        }
    }
}
