package rushhour.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Random;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class RandomMoveStrategyTest {

    @Test
    public void alwaysPicksALegalMove() {
        Board board = LevelLoader.defaultBoard();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(5));
        List<Move> legal = board.legalMoves(Player.MACHINE);
        for (int i = 0; i < 1000; i++) {
            Optional<Move> move = strategy.chooseMove(board, Player.MACHINE);
            assertTrue(move.isPresent());
            assertTrue(legal.contains(move.get()));
        }
    }

    @Test
    public void everyReachableStateIsEquallyLikely() {
        // on this board the machine can reach exactly four different states
        Board board = BoardFixtures.small();
        List<Move> legal = board.legalMoves(Player.MACHINE);
        assertEquals(4, legal.size());

        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(42));
        Map<Move, Integer> counts = new HashMap<>();
        int picks = 100000;
        for (int i = 0; i < picks; i++) {
            Move move = strategy.chooseMove(board, Player.MACHINE).get();
            counts.merge(move, 1, Integer::sum);
        }

        double expected = picks / (double) legal.size();
        for (Move move : legal) {
            int count = counts.getOrDefault(move, 0);
            assertTrue(move + " was picked " + count + " times, expected about " + expected,
                    Math.abs(count - expected) < expected * 0.05);
        }
    }

    @Test
    public void longSlidesAreChosenLikeShortOnes() {
        // C +1 and C +2 lead to different states, so both must be possible
        Board board = BoardFixtures.small();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(7));
        boolean sawShort = false;
        boolean sawLong = false;
        for (int i = 0; i < 200; i++) {
            Move move = strategy.chooseMove(board, Player.MACHINE).get();
            sawShort |= move.equals(Move.slide('C', 1));
            sawLong |= move.equals(Move.slide('C', 2));
        }
        assertTrue(sawShort);
        assertTrue(sawLong);
    }

    @Test
    public void canTakeItsHeroCarOutWhenThatIsAPossibleState() {
        Board board = BoardFixtures.humanStuck();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(1));
        assertEquals(Optional.of(Move.exit('B')), strategy.chooseMove(board, Player.MACHINE));
    }

    @Test
    public void givesNothingWhenThePlayerCannotMove() {
        Board board = BoardFixtures.humanStuck();
        RandomMoveStrategy strategy = new RandomMoveStrategy(new Random(1));
        assertFalse(strategy.chooseMove(board, Player.HUMAN).isPresent());
    }

    @Test
    public void sameSeedGivesTheSameChoices() {
        Board board = LevelLoader.defaultBoard();
        RandomMoveStrategy first = new RandomMoveStrategy(new Random(99));
        RandomMoveStrategy second = new RandomMoveStrategy(new Random(99));
        for (int i = 0; i < 50; i++) {
            assertEquals(first.chooseMove(board, Player.MACHINE), second.chooseMove(board, Player.MACHINE));
        }
    }
}
