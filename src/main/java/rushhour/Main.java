package rushhour;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.util.Optional;
import java.util.Random;
import rushhour.db.BoardRepository;
import rushhour.db.InMemoryBoardRepository;
import rushhour.db.JdbcBoardRepository;
import rushhour.db.RepositoryException;
import rushhour.game.Game;
import rushhour.game.RandomMoveStrategy;
import rushhour.io.LevelLoader;
import rushhour.model.Board;
import rushhour.ui.ConsoleMoveStrategy;
import rushhour.ui.ConsoleView;

/**
 * Usage:
 *   (no arguments)       play the default board
 *   &lt;file&gt;              play a board from a level file
 *   --load &lt;name&gt;       play a board saved in the database
 */
public class Main {
    private static final String DATABASE_URL = "jdbc:sqlite:rushhour.db";

    public static void main(String[] args) {
        try (BoardRepository repository = openRepository()) {
            Board board = chooseBoard(args, repository);
            BufferedReader in = new BufferedReader(new InputStreamReader(System.in));

            Game game = new Game(board,
                    new ConsoleMoveStrategy(in, System.out, repository),
                    new RandomMoveStrategy(new Random()));
            game.addListener(new ConsoleView(System.out));
            game.play();
        }
    }

    private static BoardRepository openRepository() {
        try {
            return new JdbcBoardRepository(DATABASE_URL);
        } catch (RepositoryException e) {
            System.out.println("Database not available (" + e.getMessage() + "). Saving works only until you quit.");
            return new InMemoryBoardRepository();
        }
    }

    private static Board chooseBoard(String[] args, BoardRepository repository) {
        if (args.length == 2 && args[0].equals("--load")) {
            try {
                Optional<Board> saved = repository.find(args[1]);
                if (saved.isPresent()) {
                    return saved.get();
                }
                System.out.println("No saved board called " + args[1] + ". Using the default board.");
            } catch (RepositoryException e) {
                System.out.println("Could not load " + args[1] + ": " + e.getMessage());
                System.out.println("Using the default board.");
            }
        } else if (args.length == 1) {
            try {
                return LevelLoader.load(Paths.get(args[0]));
            } catch (IOException e) {
                System.out.println("Could not read the file " + args[0] + ". Using the default board.");
            } catch (IllegalArgumentException e) {
                System.out.println("The level " + args[0] + " is not valid: " + e.getMessage());
                System.out.println("Using the default board.");
            }
        } else if (args.length > 0) {
            System.out.println("Unknown arguments. Using the default board.");
        }
        return LevelLoader.defaultBoard();
    }
}
