package rushhour.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.io.File;
import java.util.Arrays;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class JdbcBoardRepositoryTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private JdbcBoardRepository repo;

    @Before
    public void setUp() {
        repo = new JdbcBoardRepository("jdbc:sqlite::memory:");
    }

    @After
    public void tearDown() {
        repo.close();
    }

    @Test
    public void savedBoardCanBeLoaded() {
        Board board = LevelLoader.defaultBoard();
        repo.save("default", board);
        assertEquals(Optional.of(board), repo.find("default"));
    }

    @Test
    public void unknownNameGivesNothing() {
        assertFalse(repo.find("nothing").isPresent());
    }

    @Test
    public void verticalHeroIsSavedCorrectly() {
        repo.save("mixed", BoardFixtures.mixed());
        assertEquals(Optional.of(BoardFixtures.mixed()), repo.find("mixed"));
    }

    @Test
    public void carThatLeftIsSavedToo() {
        Board board = BoardFixtures.small()
                .apply(Move.slide('C', 2), Player.HUMAN)
                .apply(Move.exit('A'), Player.HUMAN);
        repo.save("won", board);
        assertTrue(repo.find("won").get().hasWon(Player.HUMAN));
    }

    @Test
    public void saveWithSameNameOverwrites() {
        Board first = BoardFixtures.small();
        Board second = first.apply(Move.slide('C', 1), Player.HUMAN);
        repo.save("game", first);
        repo.save("game", second);
        assertEquals(Optional.of(second), repo.find("game"));
        assertEquals(Arrays.asList("game"), repo.names());
    }

    @Test
    public void namesAreSortedAndDeleteWorks() {
        repo.save("b", BoardFixtures.small());
        repo.save("a", BoardFixtures.mixed());
        assertEquals(Arrays.asList("a", "b"), repo.names());

        repo.delete("a");
        assertFalse(repo.find("a").isPresent());
        assertEquals(Optional.of(BoardFixtures.small()), repo.find("b"));
    }

    @Test
    public void dataIsStillThereAfterReopening() throws Exception {
        String url = "jdbc:sqlite:" + new File(folder.getRoot(), "test.db").getAbsolutePath();
        JdbcBoardRepository first = new JdbcBoardRepository(url);
        first.save("kept", BoardFixtures.mixed());
        first.close();

        JdbcBoardRepository second = new JdbcBoardRepository(url);
        assertEquals(Optional.of(BoardFixtures.mixed()), second.find("kept"));
        second.close();
    }
}
