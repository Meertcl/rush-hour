package rushhour.model;

import java.util.ArrayList;
import java.util.List;
import org.junit.Test;

/** A board that breaks the rules cannot be created. */
public class BoardValidationTest {

    private static Board board(int rows, int cols, Side humanExit, Side machineExit, Vehicle... vehicles) {
        List<Vehicle> list = new ArrayList<>();
        for (Vehicle v : vehicles) {
            list.add(v);
        }
        return new Board(rows, cols, list, humanExit, machineExit);
    }

    private static Vehicle a() {
        return new Vehicle('A', 0, 0, 2, true);
    }

    private static Vehicle b() {
        return new Vehicle('B', 1, 0, 2, true);
    }

    @Test
    public void validBoardIsAccepted() {
        board(2, 4, Side.RIGHT, Side.LEFT, a(), b());
    }

    @Test(expected = IllegalArgumentException.class)
    public void overlappingVehiclesAreRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('C', 0, 1, 2, true));
    }

    @Test(expected = IllegalArgumentException.class)
    public void vehicleOutsideTheRightEdgeIsRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('C', 0, 3, 2, true));
    }

    @Test(expected = IllegalArgumentException.class)
    public void vehicleOutsideTheBottomIsRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('C', 1, 3, 2, false));
    }

    @Test(expected = IllegalArgumentException.class)
    public void vehicleWithNegativePositionIsRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('C', -1, 3, 2, false));
    }

    @Test(expected = IllegalArgumentException.class)
    public void sameIdTwiceIsRejected() {
        board(3, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('B', 2, 0, 2, true));
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingHumanHeroIsRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, b());
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingMachineHeroIsRejected() {
        board(2, 4, Side.RIGHT, Side.LEFT, a());
    }

    @Test(expected = IllegalArgumentException.class)
    public void exitMustFollowTheDirectionOfTheCar() {
        board(2, 4, Side.UP, Side.LEFT, a(), b());
    }

    @Test(expected = IllegalArgumentException.class)
    public void missingExitIsRejected() {
        board(2, 4, Side.RIGHT, null, a(), b());
    }

    @Test(expected = IllegalArgumentException.class)
    public void vehicleWithoutLengthIsRejected() {
        board(3, 4, Side.RIGHT, Side.LEFT, a(), b(), new Vehicle('C', 2, 0, 0, true));
    }

    @Test(expected = IllegalArgumentException.class)
    public void emptyGridIsRejected() {
        board(0, 4, Side.RIGHT, Side.LEFT, a(), b());
    }
}
