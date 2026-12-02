package rushhour.db;

import java.util.List;
import java.util.Optional;
import rushhour.model.Board;

/** Stores boards under a name. The rest of the program does not know where they are kept. */
public interface BoardRepository extends AutoCloseable {

    /** Saves the board. A board that already has this name is replaced. */
    void save(String name, Board board);

    Optional<Board> find(String name);

    /** Names of all saved boards, in alphabetical order. */
    List<String> names();

    void delete(String name);

    @Override
    void close();
}
