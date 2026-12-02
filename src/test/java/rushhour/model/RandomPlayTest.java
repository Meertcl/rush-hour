package rushhour.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.List;
import java.util.Random;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;

/** Plays many random games and checks that the rules hold in every position. */
public class RandomPlayTest {
    private static final int GAMES = 100;
    private static final int MAX_MOVES = 200000;

    private void playRandomGames(Board start, long seed) {
        Random random = new Random(seed);
        for (int game = 0; game < GAMES; game++) {
            Board board = start;
            Player turn = Player.HUMAN;
            boolean finished = false;

            for (int moves = 0; moves < MAX_MOVES && !finished; moves++) {
                List<Move> legal = board.legalMoves(turn);
                if (legal.isEmpty()) {
                    turn = turn.opponent();
                    if (board.legalMoves(turn).isEmpty()) {
                        finished = true;
                    }
                    continue;
                }
                Move move = legal.get(random.nextInt(legal.size()));
                Board next = board.apply(move, turn);

                // the new board has the same vehicles with the same ids
                assertEquals(board.getVehicles().size(), next.getVehicles().size());
                // only an exit move can win, and it always wins
                assertEquals(move.isExit(), next.hasWon(turn));
                assertFalse(next.hasWon(turn.opponent()));
                // the cells of the vehicles that are still on the board match the grid
                for (Vehicle v : next.getVehicles()) {
                    if (v.isOut()) {
                        continue;
                    }
                    for (int i = 0; i < v.getLength(); i++) {
                        assertEquals(v.getId(), next.cellAt(v.cellRow(i), v.cellCol(i)));
                    }
                }

                board = next;
                if (board.hasWon(turn)) {
                    finished = true;
                } else {
                    turn = turn.opponent();
                }
            }
            assertTrue("a random game should end", finished);
        }
    }

    @Test
    public void randomGamesOnTheSmallBoard() {
        playRandomGames(BoardFixtures.small(), 1);
    }

    @Test
    public void randomGamesWithAVerticalHero() {
        playRandomGames(BoardFixtures.mixed(), 2);
    }

    @Test
    public void randomGamesOnTheDefaultBoard() {
        playRandomGames(LevelLoader.defaultBoard(), 3);
    }
}
