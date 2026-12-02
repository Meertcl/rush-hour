package rushhour.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.Optional;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.db.InMemoryBoardRepository;
import rushhour.game.Game;
import rushhour.game.MoveStrategy;
import rushhour.model.Move;
import rushhour.model.Player;

public class ConsoleViewTest {

    private static MoveStrategy script(Move... moves) {
        int[] next = {0};
        return (board, player) -> next[0] < moves.length
                ? Optional.of(moves[next[0]++])
                : Optional.<Move>empty();
    }

    private String play(Game game, ByteArrayOutputStream bytes) {
        game.addListener(new ConsoleView(new PrintStream(bytes)));
        game.play();
        return bytes.toString();
    }

    @Test
    public void announcesTheExitsAtTheStart() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        String out = play(new Game(BoardFixtures.mixed(), script(), script()), bytes);

        assertTrue(out.contains("Your exit: right edge of row 3"));
        assertTrue(out.contains("Machine exit: top edge of column e"));
    }

    @Test
    public void showsTheMachineMoveAndTheWinner() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Game game = new Game(BoardFixtures.small(),
                script(Move.slide('C', 2), Move.exit('A')),
                script(Move.slide('D', -1)));
        String out = play(game, bytes);

        assertTrue(out.contains("Machine plays: D -1"));
        assertTrue(out.contains("You win!"));
        assertEquals(Player.HUMAN, game.getWinner().get());
    }

    @Test
    public void announcesTheMachineWin() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Game game = new Game(BoardFixtures.small(), script(Move.slide('D', -2)), script(Move.exit('B')));
        assertTrue(play(game, bytes).contains("The machine wins."));
    }

    @Test
    public void announcesAPassAndADraw() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Game stuck = new Game(BoardFixtures.humanStuck(), script(), script(Move.exit('B')));
        assertTrue(play(stuck, bytes).contains("You have no moves and passes."));

        bytes.reset();
        Game draw = new Game(BoardFixtures.bothStuck(), script(), script());
        assertTrue(play(draw, bytes).contains("Nobody can move. Draw."));
    }

    @Test
    public void saysWhenTheGameIsStopped() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        assertTrue(play(new Game(BoardFixtures.small(), script(), script()), bytes).contains("Game stopped."));
    }

    @Test
    public void wholeGameThroughTheConsole() {
        // the real console strategy for the human, a scripted machine
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        ConsoleMoveStrategy human = new ConsoleMoveStrategy(
                new BufferedReader(new StringReader("C 2\nA out\n")),
                out, new InMemoryBoardRepository());
        Game game = new Game(BoardFixtures.small(), human, script(Move.slide('D', -1)));
        game.addListener(new ConsoleView(out));
        game.play();

        assertTrue(bytes.toString().contains("You win!"));
    }
}
