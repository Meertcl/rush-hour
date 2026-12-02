package rushhour.ui;

import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.ScriptedStrategy;
import rushhour.db.InMemoryBoardRepository;
import rushhour.game.Game;
import rushhour.model.Board;
import rushhour.model.Move;

public class ConsoleViewTest {

    private String play(Board board, ScriptedStrategy human, ScriptedStrategy machine) {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        Game game = new Game(board, human, machine);
        game.addListener(new ConsoleView(new PrintStream(bytes)));
        game.play();
        return bytes.toString();
    }

    @Test
    public void showsTheExits() {
        String out = play(BoardFixtures.mixed(), new ScriptedStrategy(), new ScriptedStrategy());
        assertTrue(out.contains("Your exit: right edge of row 3"));
        assertTrue(out.contains("Machine exit: top edge of column e"));
    }

    @Test
    public void showsMachineMoveAndHumanWin() {
        String out = play(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('C', 2), Move.exit('A')),
                new ScriptedStrategy(Move.slide('D', -1)));
        assertTrue(out.contains("Machine plays: D -1"));
        assertTrue(out.contains("You win!"));
    }

    @Test
    public void showsMachineWin() {
        String out = play(BoardFixtures.small(),
                new ScriptedStrategy(Move.slide('D', -2)), new ScriptedStrategy(Move.exit('B')));
        assertTrue(out.contains("The machine wins."));
    }

    @Test
    public void showsPassAndDraw() {
        String out = play(BoardFixtures.humanStuck(), new ScriptedStrategy(), new ScriptedStrategy(Move.exit('B')));
        assertTrue(out.contains("You have no moves and passes."));

        out = play(BoardFixtures.bothStuck(), new ScriptedStrategy(), new ScriptedStrategy());
        assertTrue(out.contains("Nobody can move. Draw."));
    }

    @Test
    public void showsWhenGameIsStopped() {
        String out = play(BoardFixtures.small(), new ScriptedStrategy(), new ScriptedStrategy());
        assertTrue(out.contains("Game stopped."));
    }

    @Test
    public void wholeGameWithConsoleInput() {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream out = new PrintStream(bytes);
        ConsoleMoveStrategy human = new ConsoleMoveStrategy(
                new BufferedReader(new StringReader("C 2\nA out\n")), out, new InMemoryBoardRepository());
        Game game = new Game(BoardFixtures.small(), human, new ScriptedStrategy(Move.slide('D', -1)));
        game.addListener(new ConsoleView(out));
        game.play();

        assertTrue(bytes.toString().contains("You win!"));
    }
}
