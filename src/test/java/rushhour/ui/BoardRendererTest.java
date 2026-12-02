package rushhour.ui;

import static org.junit.Assert.assertEquals;

import org.junit.Test;
import rushhour.BoardFixtures;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

public class BoardRendererTest {

    private static String lines(String... lines) {
        return String.join("\n", lines) + "\n";
    }

    @Test
    public void drawsVehiclesAndHorizontalExits() {
        String expected = lines(
                "    a b c d e f ",
                "   +------------+",
                " 1 |A A C . . . >",
                " 2 |. . C . . . |",
                " 3 |. . . D . . |",
                " 4 <. . . D B B |",
                "   +------------+");
        assertEquals(expected, BoardRenderer.render(BoardFixtures.small()));
    }

    @Test
    public void marksAVerticalExitOnTheFrame() {
        String expected = lines(
                "    a b c d e f ",
                "   +--------^---+",
                " 1 |. . . . . . |",
                " 2 |. . C . D D |",
                " 3 |A A C . . . >",
                " 4 |. . . . B . |",
                " 5 |. . . . B . |",
                "   +------------+");
        assertEquals(expected, BoardRenderer.render(BoardFixtures.mixed()));
    }

    @Test
    public void aCarThatLeftTheBoardIsNotDrawn() {
        Board board = BoardFixtures.small()
                .apply(Move.slide('C', 2), Player.HUMAN)
                .apply(Move.exit('A'), Player.HUMAN);
        String expected = lines(
                "    a b c d e f ",
                "   +------------+",
                " 1 |. . . . . . >",
                " 2 |. . . . . . |",
                " 3 |. . C D . . |",
                " 4 <. . C D B B |",
                "   +------------+");
        assertEquals(expected, BoardRenderer.render(board));
    }
}
