package rushhour.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotEquals;
import static org.junit.Assert.assertTrue;

import java.util.List;
import org.junit.Before;
import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.io.LevelLoader;

public class BoardTest {
    private Board small;

    @Before
    public void setUp() {
        small = BoardFixtures.small();
    }

    private static boolean hasMovesOf(List<Move> moves, char id) {
        for (Move m : moves) {
            if (m.getVehicleId() == id) {
                return true;
            }
        }
        return false;
    }

    @Test
    public void vehicleCanSlideAnyNumberOfFreeCells() {
        List<Move> moves = small.legalMoves(Player.HUMAN);
        assertTrue(moves.contains(Move.slide('C', 1)));
        assertTrue(moves.contains(Move.slide('C', 2)));
        assertTrue(moves.contains(Move.slide('D', -1)));
        assertTrue(moves.contains(Move.slide('D', -2)));
    }

    @Test
    public void vehicleCannotLeaveTheGrid() {
        List<Move> moves = small.legalMoves(Player.HUMAN);
        assertFalse(moves.contains(Move.slide('C', -1)));
        assertFalse(moves.contains(Move.slide('C', 3)));
        assertFalse(moves.contains(Move.slide('D', 3)));
    }

    @Test
    public void vehicleCannotJumpOverAnotherVehicle() {
        // C stands right next to A, D right next to B
        assertFalse(hasMovesOf(small.legalMoves(Player.HUMAN), 'A'));
        assertFalse(hasMovesOf(small.legalMoves(Player.HUMAN), 'B'));
    }

    @Test
    public void vehiclesOnlyMoveAlongTheirAxis() {
        for (Move m : small.legalMoves(Player.HUMAN)) {
            Board next = small.apply(m, Player.HUMAN);
            Vehicle before = small.vehicle(m.getVehicleId()).get();
            Vehicle after = next.vehicle(m.getVehicleId()).get();
            if (before.isHorizontal()) {
                assertEquals(before.getRow(), after.getRow());
            } else {
                assertEquals(before.getCol(), after.getCol());
            }
        }
    }

    @Test
    public void slidingMovesTheVehicleByTheGivenDistance() {
        Board next = small.apply(Move.slide('C', 2), Player.HUMAN);
        Vehicle c = next.vehicle('C').get();
        assertEquals(2, c.getCol());
        assertEquals(2, c.getRow());
        assertEquals('C', next.cellAt(2, 2));
        assertEquals('C', next.cellAt(3, 2));
        assertEquals(Board.EMPTY, next.cellAt(0, 2));
    }

    @Test
    public void everyPlayerMayMoveEveryVehicle() {
        Board open = BoardFixtures.from(
                "size 3 6", "vehicle A a1 2 H", "vehicle B e3 2 H", "vehicle N c2 2 V",
                "exit A RIGHT", "exit B LEFT");
        // the human may slide the machine's hero car and the machine the human's one
        assertTrue(open.legalMoves(Player.HUMAN).contains(Move.slide('B', -1)));
        assertTrue(open.legalMoves(Player.MACHINE).contains(Move.slide('A', 1)));
        // and both may slide a neutral vehicle
        assertTrue(open.legalMoves(Player.HUMAN).contains(Move.slide('N', -1)));
        assertTrue(open.legalMoves(Player.MACHINE).contains(Move.slide('N', -1)));
    }

    @Test
    public void heroCannotLeaveWhileItsPathIsBlocked() {
        assertFalse(small.legalMoves(Player.HUMAN).contains(Move.exit('A')));
        assertFalse(small.legalMoves(Player.MACHINE).contains(Move.exit('B')));
    }

    @Test
    public void heroCanLeaveOnceThePathIsClear() {
        Board next = small.apply(Move.slide('C', 2), Player.HUMAN);
        assertTrue(next.legalMoves(Player.HUMAN).contains(Move.exit('A')));
    }

    @Test
    public void onlyTheOwnerCanTakeAHeroCarOut() {
        Board next = small.apply(Move.slide('C', 2), Player.HUMAN);
        assertFalse(next.legalMoves(Player.MACHINE).contains(Move.exit('A')));
        assertFalse(next.legalMoves(Player.HUMAN).contains(Move.exit('B')));
    }

    @Test
    public void heroNextToItsExitCanLeaveAtOnce() {
        Board b = BoardFixtures.from(
                "size 2 4", "vehicle A c1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        assertTrue(b.legalMoves(Player.HUMAN).contains(Move.exit('A')));
        assertTrue(b.legalMoves(Player.MACHINE).contains(Move.exit('B')));
    }

    @Test
    public void aVehicleInTheLastCellBlocksTheExit() {
        Board b = BoardFixtures.from(
                "size 2 4", "vehicle A a1 2 H", "vehicle X d1 2 V", "vehicle B a2 2 H",
                "exit A RIGHT", "exit B LEFT");
        // X fills the last column, so A cannot get out. B goes to the left and is not affected.
        assertFalse(b.legalMoves(Player.HUMAN).contains(Move.exit('A')));
        assertTrue(b.legalMoves(Player.MACHINE).contains(Move.exit('B')));
    }

    @Test
    public void leavingTheBoardWinsTheGame() {
        Board next = small.apply(Move.slide('C', 2), Player.HUMAN);
        Board end = next.apply(Move.exit('A'), Player.HUMAN);
        assertTrue(end.hasWon(Player.HUMAN));
        assertFalse(end.hasWon(Player.MACHINE));
        assertTrue(end.heroOf(Player.HUMAN).isOut());
        assertEquals(Board.EMPTY, end.cellAt(0, 0));
    }

    @Test
    public void noOneHasWonAtTheStart() {
        assertFalse(small.hasWon(Player.HUMAN));
        assertFalse(small.hasWon(Player.MACHINE));
    }

    @Test
    public void verticalHeroLeavesThroughTheTop() {
        Board b = BoardFixtures.mixed();
        assertFalse(b.legalMoves(Player.MACHINE).contains(Move.exit('B')));
        Board next = b.apply(Move.slide('C', 2), Player.HUMAN);       // C down, row 2-3 of column c are free now
        next = next.apply(Move.slide('D', -2), Player.MACHINE);       // D left, column e is free
        assertTrue(next.legalMoves(Player.MACHINE).contains(Move.exit('B')));
        assertTrue(next.apply(Move.exit('B'), Player.MACHINE).hasWon(Player.MACHINE));
    }

    @Test
    public void applyDoesNotChangeTheOldBoard() {
        Board before = BoardFixtures.small();
        Board after = small.apply(Move.slide('C', 1), Player.HUMAN);
        assertEquals(before, small);
        assertNotEquals(small, after);
        assertEquals(0, small.vehicle('C').get().getRow());
    }

    @Test(expected = IllegalArgumentException.class)
    public void applyRejectsAnIllegalMove() {
        small.apply(Move.slide('A', 1), Player.HUMAN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void applyRejectsAMoveOfAnUnknownVehicle() {
        small.apply(Move.slide('Z', 1), Player.HUMAN);
    }

    @Test(expected = IllegalArgumentException.class)
    public void humanCannotTakeTheMachineCarOut() {
        Board b = BoardFixtures.from(
                "size 2 4", "vehicle A c1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        b.apply(Move.exit('B'), Player.HUMAN);
    }

    @Test
    public void successorsGiveOneBoardPerLegalMove() {
        List<Move> moves = small.legalMoves(Player.MACHINE);
        List<Successor> successors = small.successors(Player.MACHINE);
        assertEquals(moves.size(), successors.size());
        for (int i = 0; i < moves.size(); i++) {
            assertEquals(moves.get(i), successors.get(i).getMove());
            assertEquals(small.apply(moves.get(i), Player.MACHINE), successors.get(i).getBoard());
        }
    }

    @Test
    public void successorsAreAllDifferent() {
        Board start = LevelLoader.defaultBoard();
        List<Successor> successors = start.successors(Player.HUMAN);
        for (int i = 0; i < successors.size(); i++) {
            for (int j = i + 1; j < successors.size(); j++) {
                assertNotEquals(successors.get(i).getBoard(), successors.get(j).getBoard());
            }
        }
    }

    @Test
    public void boardsWithTheSameVehiclesAreEqual() {
        assertEquals(BoardFixtures.small(), BoardFixtures.small());
        assertEquals(BoardFixtures.small().hashCode(), BoardFixtures.small().hashCode());
        assertNotEquals(BoardFixtures.small(), BoardFixtures.mixed());
    }

    @Test
    public void boardsWithDifferentExitsAreNotEqual() {
        Board leftExit = BoardFixtures.from(
                "size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B LEFT");
        Board rightExit = BoardFixtures.from(
                "size 2 4", "vehicle A a1 2 H", "vehicle B a2 2 H", "exit A RIGHT", "exit B RIGHT");
        assertNotEquals(leftExit, rightExit);
    }

    @Test(expected = UnsupportedOperationException.class)
    public void vehicleListCannotBeChangedFromOutside() {
        small.getVehicles().clear();
    }
}
