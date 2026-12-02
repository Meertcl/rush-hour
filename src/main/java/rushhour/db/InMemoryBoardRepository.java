package rushhour.db;

import java.util.ArrayList;
import java.util.Map;
import java.util.List;
import java.util.Optional;
import java.util.TreeMap;
import rushhour.model.Board;

/** Keeps boards in memory only. Used as a fallback and in tests. */
public class InMemoryBoardRepository implements BoardRepository {
    private final Map<String, Board> boards = new TreeMap<>();

    @Override
    public void save(String name, Board board) {
        boards.put(name, board);
    }

    @Override
    public Optional<Board> find(String name) {
        return Optional.ofNullable(boards.get(name));
    }

    @Override
    public List<String> names() {
        return new ArrayList<>(boards.keySet());
    }

    @Override
    public void delete(String name) {
        boards.remove(name);
    }

    @Override
    public void close() {
    }
}
