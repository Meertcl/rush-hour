package rushhour.game;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.ScriptedStrategy;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class GameTest {

    // remembers the events so the test can check them
    private static class Recorder implements GameListener {
        final List<String> events = new ArrayList<>();

        @Override
        public void gameStarted(Board board) {
            events.add("start");
        }

        @Override
        public void turnStarted(Player player, Board board) {
            events.add("turn " + player);
        }

        @Override
        public void moved(Player player, Move move, Board board) {
            events.add("move " + player + " " + move);
        }

        @Override
        public void passed(Player player) {
            events.add("pass " + player);
        }

        @Override
        public void gameFinished(Optional<Player> winner, Board board) {
            events.add("finished " + (winner.isPresent() ? winner.get().toString() : "nobody"));
        }

        @Override
        public void gameStopped() {
            events.add("stopped");
        }
    }

    @Test
    public void humanMovesFirst() {
        ScriptedStrategy human = new ScriptedStrategy(Move.slide('C', 1));
        ScriptedStrategy machine = new ScriptedStrategy(Move.slide('D', -1));
        Game game = new Game(BoardFixtures.small(), human, machine);

        assertEquals(Player.HUMAN, game.getCurrentPlayer());
        game.playTurn();

        assertEquals(1, human.timesAsked());
        assertEquals(0, machine.timesAsked());
        assertEquals(Player.MACHINE, game.getCurrentPlayer());
    }

    @Test
    public void turnsAlternate() {
        ScriptedStrategy human = new ScriptedStrategy(Move.slide('C', 1), Move.slide('C', 1));
        ScriptedStrategy machine = new ScriptedStrategy(Move.slide('D', -1), Move.slide('D', -1));
        Game game = new Game(BoardFixtures.small(), human, machine);

        game.playTurn();
        game.playTurn();
        game.playTurn();
        assertEquals(2, human.timesAsked());
        assertEquals(1, machine.timesAsked());
        assertEquals(Player.MACHINE, game.getCurrentPlayer());
    }

    @Test
    public void movesChangeTheBoard() {
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('C', 2)), new ScriptedStrategy());
        game.playTurn();
        assertEquals(2, game.getBoard().vehicle('C').get().getRow());
    }

    @Test
    public void humanWinsByLeavingTheBoard() {
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('C', 2), Move.exit('A')),
                new ScriptedStrategy(Move.slide('D', -1)));
        game.play();

        assertTrue(game.isOver());
        assertEquals(Optional.of(Player.HUMAN), game.getWinner());
        assertTrue(game.getBoard().hasWon(Player.HUMAN));
    }

    @Test
    public void machineWinsByLeavingTheBoard() {
        // the human clears row 4 by accident
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('D', -2)),
                new ScriptedStrategy(Move.exit('B')));
        game.play();

        assertEquals(Optional.of(Player.MACHINE), game.getWinner());
    }

    @Test
    public void gameEndsAtOnceWhenAHeroLeaves() {
        ScriptedStrategy machine = new ScriptedStrategy(Move.slide('D', -1));
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('C', 2), Move.exit('A'), Move.slide('C', -1)), machine);
        game.play();
        assertEquals(1, machine.timesAsked());
    }

    @Test
    public void gameStopsWhenAPlayerQuits() {
        Recorder recorder = new Recorder();
        Game game = new Game(BoardFixtures.small(), new ScriptedStrategy(), new ScriptedStrategy());
        game.addListener(recorder);
        game.play();

        assertTrue(game.isOver());
        assertFalse(game.getWinner().isPresent());
        assertEquals(Arrays.asList("start", "turn HUMAN", "stopped"), recorder.events);
    }

    @Test
    public void playerWithoutMovesPassesAndTheOpponentContinues() {
        Recorder recorder = new Recorder();
        ScriptedStrategy human = new ScriptedStrategy();
        Game game = new Game(BoardFixtures.humanStuck(), human, new ScriptedStrategy(Move.exit('B')));
        game.addListener(recorder);
        game.play();

        assertEquals(0, human.timesAsked());
        assertEquals(Optional.of(Player.MACHINE), game.getWinner());
        assertEquals(Arrays.asList("start", "pass HUMAN", "turn MACHINE", "move MACHINE B out",
                "finished MACHINE"), recorder.events);
    }

    @Test
    public void nobodyWinsWhenNobodyCanMove() {
        Recorder recorder = new Recorder();
        Game game = new Game(BoardFixtures.bothStuck(), new ScriptedStrategy(), new ScriptedStrategy());
        game.addListener(recorder);
        game.play();

        assertTrue(game.isOver());
        assertFalse(game.getWinner().isPresent());
        assertEquals(Arrays.asList("start", "finished nobody"), recorder.events);
    }

    @Test
    public void listenersSeeEveryEventInOrder() {
        Recorder recorder = new Recorder();
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('C', 2), Move.exit('A')),
                new ScriptedStrategy(Move.slide('D', -1)));
        game.addListener(recorder);
        game.play();

        assertEquals(Arrays.asList(
                "start",
                "turn HUMAN", "move HUMAN C +2",
                "turn MACHINE", "move MACHINE D -1",
                "turn HUMAN", "move HUMAN A out",
                "finished HUMAN"), recorder.events);
    }

    @Test(expected = IllegalStateException.class)
    public void cannotPlayAfterTheGameIsOver() {
        Game game = new Game(BoardFixtures.bothStuck(), new ScriptedStrategy(), new ScriptedStrategy());
        game.play();
        game.playTurn();
    }

    @Test(expected = IllegalArgumentException.class)
    public void illegalMoveFromAStrategyIsRejected() {
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('A', 1)), new ScriptedStrategy());
        game.playTurn();
    }

    @Test(expected = IllegalArgumentException.class)
    public void aPlayerCannotLeaveWithTheOpponentsCar() {
        Game game = new Game(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('D', -2), Move.exit('B')),
                new ScriptedStrategy(Move.slide('C', 1)));
        game.playTurn();
        game.playTurn();
        game.playTurn();
    }
}
