package rushhour.db;

import static org.junit.Assert.assertEquals;

import java.io.File;
import java.util.Optional;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import rushhour.BoardFixtures;
import rushhour.model.Board;

/** Runs the shared tests against a real SQLite database (in memory) and a few extra ones. */
public class JdbcBoardRepositoryTest extends BoardRepositoryContract {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    @Override
    protected BoardRepository createRepository() {
        return new JdbcBoardRepository("jdbc:sqlite::memory:");
    }

    @Test
    public void boardsStayInTheFileAfterTheConnectionIsClosed() throws Exception {
        File file = new File(folder.getRoot(), "games.db");
        String url = "jdbc:sqlite:" + file.getAbsolutePath();
        Board board = BoardFixtures.mixed();

        try (JdbcBoardRepository first = new JdbcBoardRepository(url)) {
            first.save("kept", board);
        }
        try (JdbcBoardRepository second = new JdbcBoardRepository(url)) {
            assertEquals(Optional.of(board), second.find("kept"));
        }
    }

    @Test
    public void namesWithQuotesAreStoredSafely() {
        repository.save("it's \"mine\"; DROP TABLE boards;--", BoardFixtures.small());

        assertEquals(Optional.of(BoardFixtures.small()), repository.find("it's \"mine\"; DROP TABLE boards;--"));
        assertEquals(1, repository.names().size());
    }

    @Test(expected = RepositoryException.class)
    public void unknownDatabaseUrlIsAnError() {
        new JdbcBoardRepository("jdbc:nonexistent:somewhere");
    }
}
