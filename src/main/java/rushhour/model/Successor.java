package rushhour.model;

/** A board that can be reached in one turn, together with the move that leads to it. */
public final class Successor {
    private final Move move;
    private final Board board;

    public Successor(Move move, Board board) {
        this.move = move;
        this.board = board;
    }

    public Move getMove() {
        return move;
    }

    public Board getBoard() {
        return board;
    }
}
