package rushhour.db;

import java.util.List;
import java.util.Optional;
import rushhour.model.Board;

// saves boards by name (repository pattern)
public interface BoardRepository extends AutoCloseable {

    // overwrites if the name already exists
    void save(String name, Board board);

    Optional<Board> find(String name);

    // sorted by name
    List<String> names();

    void delete(String name);

    @Override
    void close();
}
