package rushhour.ui;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.PrintStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Optional;
import rushhour.db.BoardRepository;
import rushhour.game.MoveStrategy;
import rushhour.model.Board;
import rushhour.model.Move;
import rushhour.model.Player;

/** The human player: reads commands from the console until a legal move is typed. */
public class ConsoleMoveStrategy implements MoveStrategy {
    private final BufferedReader in;
    private final PrintStream out;
    private final BoardRepository repository;

    public ConsoleMoveStrategy(BufferedReader in, PrintStream out, BoardRepository repository) {
        this.in = in;
        this.out = out;
        this.repository = repository;
    }

    @Override
    public Optional<Move> chooseMove(Board board, Player player) {
        while (true) {
            out.print("Your move: ");
            String line = readLine();
            if (line == null) {
                return Optional.empty();
            }
            String[] words = line.trim().split("\\s+");
            String command = words[0].toLowerCase();

            if (command.equals("quit")) {
                return Optional.empty();
            } else if (command.isEmpty() || command.equals("help")) {
                printHelp();
            } else if (command.equals("save")) {
                save(board, words);
            } else if (command.equals("list")) {
                list();
            } else {
                Optional<Move> move = tryMove(board, player, words);
                if (move.isPresent()) {
                    return move;
                }
            }
        }
    }

    /** Returns the move if the words make a legal move, otherwise tells the player why not. */
    private Optional<Move> tryMove(Board board, Player player, String[] words) {
        Move move = parseMove(words);
        if (move == null) {
            out.println("I did not understand that. Type help.");
        } else if (!board.vehicle(move.getVehicleId()).isPresent()) {
            out.println("There is no vehicle " + move.getVehicleId() + ".");
        } else if (!board.isLegal(move, player)) {
            out.println("That move is not possible.");
        } else {
            return Optional.of(move);
        }
        return Optional.empty();
    }

    /** "C 2", "c -1" or "A out". Returns null if the words are not a move. */
    private Move parseMove(String[] words) {
        if (words.length != 2 || words[0].length() != 1) {
            return null;
        }
        char id = Character.toUpperCase(words[0].charAt(0));
        String what = words[1].toLowerCase();
        if (what.equals("out") || what.equals("exit")) {
            return Move.exit(id);
        }
        try {
            int distance = Integer.parseInt(what);
            return distance == 0 ? null : Move.slide(id, distance);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private void save(Board board, String[] words) {
        if (words.length != 2) {
            out.println("Use: save <name>");
            return;
        }
        try {
            repository.save(words[1], board);
            out.println("Board saved as " + words[1] + ".");
        } catch (RuntimeException e) {
            out.println("Could not save the board: " + e.getMessage());
        }
    }

    private void list() {
        List<String> names = repository.names();
        out.println(names.isEmpty() ? "No saved boards." : "Saved boards: " + String.join(", ", names));
    }

    private void printHelp() {
        out.println("Commands:");
        out.println("  <vehicle> <n>   slide a vehicle n cells (positive = right/down, negative = left/up), e.g. C 2");
        out.println("  A out           slide your car off the board through your exit");
        out.println("  save <name>     save the board in the database");
        out.println("  list            show the saved boards");
        out.println("  help, quit");
    }

    private String readLine() {
        try {
            return in.readLine();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
