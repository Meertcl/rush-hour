package rushhour.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Optional;
import org.junit.After;
import org.junit.Before;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** What every {@link BoardRepository} has to do. Each implementation has a test class that extends this one. */
public abstract class BoardRepositoryContract {
    protected BoardRepository repository;

    protected abstract BoardRepository createRepository() throws Exception;

    @Before
    public void openRepository() throws Exception {
        repository = createRepository();
    }

    @After
    public void closeRepository() {
        repository.close();
    }

    @Test
    public void savedBoardCanBeReadBack() {
        Board board = LevelLoader.defaultBoard();
        repository.save("default", board);
        assertEquals(Optional.of(board), repository.find("default"));
    }

    @Test
    public void unknownNameGivesNothing() {
        assertFalse(repository.find("nothing").isPresent());
    }

    @Test
    public void boardWithAVerticalHeroSurvivesTheRoundTrip() {
        Board board = BoardFixtures.mixed();
        repository.save("mixed", board);
        assertEquals(Optional.of(board), repository.find("mixed"));
    }

    @Test
    public void carThatLeftTheBoardIsRemembered() {
        Board board = BoardFixtures.small()
                .apply(Move.slide('C', 2), Player.HUMAN)
                .apply(Move.exit('A'), Player.HUMAN);
        repository.save("won", board);

        Board loaded = repository.find("won").get();
        assertEquals(board, loaded);
        assertTrue(loaded.hasWon(Player.HUMAN));
    }

    @Test
    public void savingAgainUnderTheSameNameReplacesTheBoard() {
        Board first = BoardFixtures.small();
        Board second = first.apply(Move.slide('C', 1), Player.HUMAN);
        repository.save("game", first);
        repository.save("game", second);

        assertEquals(Optional.of(second), repository.find("game"));
        assertEquals(Arrays.asList("game"), repository.names());
    }

    @Test
    public void boardsWithDifferentNamesDoNotMix() {
        repository.save("one", BoardFixtures.small());
        repository.save("two", BoardFixtures.mixed());

        assertEquals(Optional.of(BoardFixtures.small()), repository.find("one"));
        assertEquals(Optional.of(BoardFixtures.mixed()), repository.find("two"));
    }

    @Test
    public void namesAreListedInAlphabeticalOrder() {
        repository.save("b", BoardFixtures.small());
        repository.save("c", BoardFixtures.small());
        repository.save("a", BoardFixtures.small());
        assertEquals(Arrays.asList("a", "b", "c"), repository.names());
    }

    @Test
    public void noNamesWhenNothingIsSaved() {
        assertTrue(repository.names().isEmpty());
    }

    @Test
    public void deleteRemovesTheBoard() {
        repository.save("x", BoardFixtures.small());
        repository.save("y", BoardFixtures.mixed());
        repository.delete("x");

        assertFalse(repository.find("x").isPresent());
        assertEquals(Optional.of(BoardFixtures.mixed()), repository.find("y"));
        assertEquals(Arrays.asList("y"), repository.names());
    }

    @Test
    public void deletingAnUnknownNameDoesNothing() {
        repository.save("x", BoardFixtures.small());
        repository.delete("nothing");
        assertEquals(Arrays.asList("x"), repository.names());
    }
}
