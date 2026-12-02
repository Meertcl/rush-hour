package rushhour.db;

public class InMemoryBoardRepositoryTest extends BoardRepositoryContract {

    @Override
    protected BoardRepository createRepository() {
        return new InMemoryBoardRepository();
    }
}
