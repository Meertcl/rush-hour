package rushhour.ui;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.io.StringReader;
import java.util.Locale;
import java.util.Optional;
import org.junit.Before;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.db.BoardRepository;
import rushhour.db.InMemoryBoardRepository;
import rushhour.db.RepositoryException;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class ConsoleMoveStrategyTest {
    private Board board;
    private BoardRepository repository;
    private ByteArrayOutputStream captured;

    @Before
    public void setUp() {
        board = BoardFixtures.small();
        repository = new InMemoryBoardRepository();
        captured = new ByteArrayOutputStream();
    }

    private Optional<Move> ask(String input) {
        return ask(input, repository);
    }

    private Optional<Move> ask(String input, BoardRepository repo) {
        ConsoleMoveStrategy strategy = new ConsoleMoveStrategy(
                new BufferedReader(new StringReader(input)), new PrintStream(captured), repo);
        return strategy.chooseMove(board, Player.HUMAN);
    }

    private String output() {
        return captured.toString();
    }

    @Test
    public void readsAMove() {
        assertEquals(Optional.of(Move.slide('C', 2)), ask("C 2\n"));
    }

    @Test
    public void acceptsLowerCaseSignsAndNegativeDistances() {
        assertEquals(Optional.of(Move.slide('C', 1)), ask("c +1\n"));
        assertEquals(Optional.of(Move.slide('D', -2)), ask("d -2\n"));
    }

    @Test
    public void readsAnExitMove() {
        board = board.apply(Move.slide('C', 2), Player.HUMAN);
        assertEquals(Optional.of(Move.exit('A')), ask("A out\n"));
    }

    @Test
    public void keepsAskingUntilTheMoveIsLegal() {
        Optional<Move> move = ask("hello\nZ 1\nC 9\nC 0\nB out\nC two\nC 1 2\nC 2\n");

        assertEquals(Optional.of(Move.slide('C', 2)), move);
        String out = output();
        assertTrue(out.contains("I did not understand that."));
        assertTrue(out.contains("There is no vehicle Z."));
        assertTrue(out.contains("That move is not possible."));
    }

    @Test
    public void acceptsTheMacNonBreakingSpace() {
        board = board.apply(Move.slide('C', 2), Player.HUMAN);
        assertEquals(Optional.of(Move.exit('A')), ask("A\u00A0out\n"));
    }

    @Test
    public void worksWithTurkishLocale() {
        Locale old = Locale.getDefault();
        Locale.setDefault(new Locale("tr", "TR"));
        try {
            board = board.apply(Move.slide('C', 2), Player.HUMAN);
            assertEquals(Optional.of(Move.exit('A')), ask("A EXIT\n"));
            assertFalse(ask("QUIT\n").isPresent());
        } finally {
            Locale.setDefault(old);
        }
    }

    @Test
    public void quitStopsTheGame() {
        assertFalse(ask("quit\n").isPresent());
    }

    @Test
    public void endOfInputStopsTheGame() {
        assertFalse(ask("").isPresent());
        assertFalse(ask("C x\n").isPresent());
    }

    @Test
    public void helpListsTheCommands() {
        ask("help\nquit\n");
        String out = output();
        assertTrue(out.contains("save <name>"));
        assertTrue(out.contains("A out"));
    }

    @Test
    public void emptyLineShowsTheHelp() {
        ask("\nquit\n");
        assertTrue(output().contains("Commands:"));
    }

    @Test
    public void saveStoresTheBoardInTheRepository() {
        ask("save first\nquit\n");

        assertEquals(Optional.of(board), repository.find("first"));
        assertTrue(output().contains("Board saved as first."));
    }

    @Test
    public void saveNeedsAName() {
        ask("save\nquit\n");
        assertTrue(output().contains("Use: save <name>"));
        assertTrue(repository.names().isEmpty());
    }

    @Test
    public void listShowsTheSavedBoards() {
        ask("list\nsave b\nsave a\nlist\nquit\n");
        String out = output();
        assertTrue(out.contains("No saved boards."));
        assertTrue(out.contains("Saved boards: a, b"));
    }

    @Test
    public void gameGoesOnWhenSavingFails() {
        BoardRepository broken = new InMemoryBoardRepository() {
            @Override
            public void save(String name, Board b) {
                throw new RepositoryException("disk full", null);
            }
        };
        Optional<Move> move = ask("save x\nC 1\n", broken);

        assertEquals(Optional.of(Move.slide('C', 1)), move);
        assertTrue(output().contains("Could not save the board: disk full"));
    }
}
