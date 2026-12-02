package rushhour.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class RandomMoveStrategyTest {

    @Test
    public void picksOnlyLegalMoves() {
        Board board = LevelLoader.defaultBoard();
        RandomMoveStrategy machine = new RandomMoveStrategy(new Random(5));
        List<Move> legal = board.legalMoves(Player.MACHINE);
        for (int i = 0; i < 500; i++) {
            assertTrue(legal.contains(machine.chooseMove(board, Player.MACHINE).get()));
        }
    }

    @Test
    public void everyMoveIsPickedAboutEquallyOften() {
        // on the small board the machine has 4 possible moves
        Board board = BoardFixtures.small();
        List<Move> legal = board.legalMoves(Player.MACHINE);
        assertEquals(4, legal.size());

        RandomMoveStrategy machine = new RandomMoveStrategy(new Random(42));
        Map<Move, Integer> counts = new HashMap<>();
        for (int i = 0; i < 40000; i++) {
            Move m = machine.chooseMove(board, Player.MACHINE).get();
            counts.put(m, counts.getOrDefault(m, 0) + 1);
        }
        // each should be close to 10000
        for (Move m : legal) {
            int c = counts.getOrDefault(m, 0);
            assertTrue(m + " was picked " + c + " times", c > 9500 && c < 10500);
        }
    }

    @Test
    public void takesItsCarOutIfThatIsTheOnlyMove() {
        Board board = BoardFixtures.humanStuck();
        RandomMoveStrategy machine = new RandomMoveStrategy(new Random(1));
        assertEquals(Move.exit('B'), machine.chooseMove(board, Player.MACHINE).get());
    }

    @Test
    public void returnsEmptyIfThereIsNoMove() {
        RandomMoveStrategy machine = new RandomMoveStrategy(new Random(1));
        assertFalse(machine.chooseMove(BoardFixtures.humanStuck(), Player.HUMAN).isPresent());
    }
}
