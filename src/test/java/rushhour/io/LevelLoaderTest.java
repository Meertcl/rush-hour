package rushhour.io;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import static org.junit.Assert.fail;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.util.Arrays;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;
import rushhour.model.Side;
import rushhour.model.Vehicle;

public class LevelLoaderTest {

    @Rule
    public TemporaryFolder folder = new TemporaryFolder();

    private static void assertRejected(String... lines) {
        try {
            LevelLoader.parse(Arrays.asList(lines));
        } catch (IllegalArgumentException expected) {
            return;
        }
        fail("This level should be rejected: " + String.join(" / ", lines));
    }

    @Test
    public void readsSizeVehiclesAndExits() {
        Board b = LevelLoader.parse(Arrays.asList(
                "size 4 6", "vehicle A a1 2 H", "vehicle B e4 2 H", "vehicle C c1 3 V",
                "exit A RIGHT", "exit B LEFT"));
        assertEquals(4, b.getRows());
        assertEquals(6, b.getCols());
        assertEquals(3, b.getVehicles().size());
        Vehicle c = b.vehicle('C').get();
        assertEquals(0, c.getRow());
        assertEquals(2, c.getCol());
        assertEquals(3, c.getLength());
        assertFalse(c.isHorizontal());
        assertEquals(Side.RIGHT, b.exitOf(Player.HUMAN));
        assertEquals(Side.LEFT, b.exitOf(Player.MACHINE));
    }

    @Test
    public void ignoresCommentsBlankLinesAndCase() {
        Board b = LevelLoader.parse(Arrays.asList(
                "# a level", "", "SIZE 2 4  # tiny", "  vehicle a a1 2 h  ", "vehicle b a2 2 h",
                "exit a right", "exit b left"));
        assertEquals(2, b.getRows());
        assertTrue(b.vehicle('A').isPresent());
        assertEquals(Side.LEFT, b.exitOf(Player.MACHINE));
    }

    @Test
    public void heroCarsCanBeOnDifferentAxes() {
        Board b = LevelLoader.parse(Arrays.asList(
                "size 5 6", "vehicle A a3 2 H", "vehicle B e4 2 V", "exit A RIGHT", "exit B UP"));
        assertTrue(b.heroOf(Player.HUMAN).isHorizontal());
        assertFalse(b.heroOf(Player.MACHINE).isHorizontal());
        assertEquals(Side.UP, b.exitOf(Player.MACHINE));
    }

    @Test
    public void defaultBoardIsA6By12BoardWithBothHeroes() {
        Board b = LevelLoader.defaultBoard();
        assertEquals(6, b.getRows());
        assertEquals(12, b.getCols());
        assertEquals(Side.RIGHT, b.exitOf(Player.HUMAN));
        assertEquals(Side.LEFT, b.exitOf(Player.MACHINE));
        assertFalse(b.hasWon(Player.HUMAN));
        assertFalse(b.hasWon(Player.MACHINE));
    }

    @Test
    public void nobodyCanLeaveOnTheDefaultBoardAtTheStart() {
        Board b = LevelLoader.defaultBoard();
        assertFalse(b.legalMoves(Player.HUMAN).contains(Move.exit('A')));
        assertFalse(b.legalMoves(Player.MACHINE).contains(Move.exit('B')));
    }

    @Test
    public void loadsALevelFile() throws IOException {
        File file = folder.newFile("level.txt");
        Files.write(file.toPath(), Arrays.asList(
                "size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT"));
        Board b = LevelLoader.load(file.toPath());
        assertEquals(2, b.getRows());
        assertEquals(4, b.getCols());
    }

    @Test(expected = IOException.class)
    public void missingFileIsAnIoError() throws IOException {
        LevelLoader.load(new File(folder.getRoot(), "nothing.txt").toPath());
    }

    @Test
    public void rejectsBadLevels() {
        String[] goodVehicles = {"vehicle A a1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT"};
        assertRejected(goodVehicles);                                                       // no size
        assertRejected("size 0 4", goodVehicles[0], goodVehicles[1], goodVehicles[2], goodVehicles[3]);
        assertRejected("size two 4", goodVehicles[0], goodVehicles[1], goodVehicles[2], goodVehicles[3]);
        assertRejected("size 2 27", goodVehicles[0], goodVehicles[1], goodVehicles[2], goodVehicles[3]);
        assertRejected("size 100 4", goodVehicles[0], goodVehicles[1], goodVehicles[2], goodVehicles[3]);
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A RIGHT");   // no exit of B
        assertRejected("size 2 4", "vehicle A a1 2 H", "exit A RIGHT", "exit B LEFT");         // no hero B
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A UP", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A NOWHERE", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit C RIGHT", "exit A RIGHT", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A a1 2 X", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        assertRejected("size 2 4", "vehicle AB a1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A 11 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A a1 two H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle B a1 2 H", "exit A RIGHT", "exit B LEFT");  // overlap
        assertRejected("size 2 4", "vehicle A c1 3 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");  // outside
        assertRejected("size 2 4", "vehicle A a1 2 H", "vehicle A a2 2 H", "exit A RIGHT", "exit B LEFT");  // same id twice
        assertRejected("size 2 4", "this is not a level");
    }
}
