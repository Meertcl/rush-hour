package rushhour;

import java.util.Arrays;
import rushhour.io.LevelLoader;
import rushhour.model.Board;

/** Small boards used by many tests. */
public final class BoardFixtures {

    private BoardFixtures() {
    }

    public static Board from(String... lines) {
        return LevelLoader.parse(Arrays.asList(lines));
    }

    /**
     * <pre>
     *     a b c d e f
     *  1  A A C . . .   exit of A: right
     *  2  . . C . . .
     *  3  . . . D . .
     *  4  . . . D B B   exit of B: left
     * </pre>
     */
    public static Board small() {
        return from(
                "size 4 6",
                "vehicle A a1 2 H",
                "vehicle B e4 2 H",
                "vehicle C c1 2 V",
                "vehicle D d3 2 V",
                "exit A RIGHT",
                "exit B LEFT");
    }

    /** A is horizontal, B is vertical and leaves through the top. */
    public static Board mixed() {
        return from(
                "size 5 6",
                "vehicle A a3 2 H",
                "vehicle B e4 2 V",
                "vehicle C c2 2 V",
                "vehicle D e2 2 H",
                "exit A RIGHT",
                "exit B UP");
    }

    /** Nothing can slide. The human cannot leave, but the machine can. */
    public static Board humanStuck() {
        return from(
                "size 2 4",
                "vehicle A a1 2 H",
                "vehicle X c1 2 H",
                "vehicle B a2 2 H",
                "vehicle Y c2 2 H",
                "exit A RIGHT",
                "exit B LEFT");
    }

    /** Nothing can slide and neither hero car can leave. */
    public static Board bothStuck() {
        return from(
                "size 2 4",
                "vehicle A a1 2 H",
                "vehicle X c1 2 H",
                "vehicle Z a2 1 H",
                "vehicle B b2 2 H",
                "vehicle Y d2 1 H",
                "exit A RIGHT",
                "exit B LEFT");
    }
}
