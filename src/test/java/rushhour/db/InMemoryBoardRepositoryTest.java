package rushhour.db;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Optional;
import org.junit.Test;
import rushhour.BoardFixtures;

public class InMemoryBoardRepositoryTest {

    @Test
    public void saveAndFind() {
        InMemoryBoardRepository repo = new InMemoryBoardRepository();
        repo.save("one", BoardFixtures.small());
        assertEquals(Optional.of(BoardFixtures.small()), repo.find("one"));
        assertFalse(repo.find("two").isPresent());
    }

    @Test
    public void namesAndDelete() {
        InMemoryBoardRepository repo = new InMemoryBoardRepository();
        repo.save("b", BoardFixtures.small());
        repo.save("a", BoardFixtures.mixed());
        assertEquals(Arrays.asList("a", "b"), repo.names());

        repo.delete("a");
        assertEquals(Arrays.asList("b"), repo.names());
        repo.delete("b");
        assertTrue(repo.names().isEmpty());
    }
}
