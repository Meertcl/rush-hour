package rushhour.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import rushhour.model.Board;
import rushhour.model.Player;
import rushhour.model.Side;
import rushhour.model.Vehicle;

/**
 * Saves boards in a relational database through JDBC. Two tables: one row per board
 * and one row per vehicle of that board.
 */
public class JdbcBoardRepository implements BoardRepository {
    private static final String CREATE_BOARDS =
            "CREATE TABLE IF NOT EXISTS boards ("
            + " name TEXT PRIMARY KEY,"
            + " row_count INTEGER NOT NULL,"
            + " col_count INTEGER NOT NULL,"
            + " human_exit TEXT NOT NULL,"
            + " machine_exit TEXT NOT NULL)";

    private static final String CREATE_VEHICLES =
            "CREATE TABLE IF NOT EXISTS vehicles ("
            + " board_name TEXT NOT NULL REFERENCES boards(name),"
            + " vehicle_id TEXT NOT NULL,"
            + " top_row INTEGER NOT NULL,"
            + " left_col INTEGER NOT NULL,"
            + " length INTEGER NOT NULL,"
            + " horizontal INTEGER NOT NULL,"
            + " is_out INTEGER NOT NULL,"
            + " PRIMARY KEY (board_name, vehicle_id))";

    private final Connection connection;

    /** @param url a JDBC url, for example jdbc:sqlite:rushhour.db */
    public JdbcBoardRepository(String url) {
        try {
            connection = DriverManager.getConnection(url);
            try (Statement st = connection.createStatement()) {
                st.execute(CREATE_BOARDS);
                st.execute(CREATE_VEHICLES);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot open the database " + url, e);
        }
    }

    @Override
    public void save(String name, Board board) {
        try {
            connection.setAutoCommit(false);
            try {
                deleteRows(name);
                insertBoard(name, board);
                insertVehicles(name, board);
                connection.commit();
            } catch (SQLException | RuntimeException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot save the board " + name, e);
        }
    }

    @Override
    public Optional<Board> find(String name) {
        try {
            String sql = "SELECT row_count, col_count, human_exit, machine_exit FROM boards WHERE name = ?";
            int rows;
            int cols;
            Side humanExit;
            Side machineExit;
            try (PreparedStatement ps = connection.prepareStatement(sql)) {
                ps.setString(1, name);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        return Optional.empty();
                    }
                    rows = rs.getInt("row_count");
                    cols = rs.getInt("col_count");
                    humanExit = Side.parse(rs.getString("human_exit"));
                    machineExit = Side.parse(rs.getString("machine_exit"));
                }
            }
            return Optional.of(new Board(rows, cols, loadVehicles(name), humanExit, machineExit));
        } catch (SQLException | IllegalArgumentException e) {
            throw new RepositoryException("Cannot read the board " + name, e);
        }
    }

    @Override
    public List<String> names() {
        List<String> names = new ArrayList<>();
        try (Statement st = connection.createStatement();
                ResultSet rs = st.executeQuery("SELECT name FROM boards ORDER BY name")) {
            while (rs.next()) {
                names.add(rs.getString("name"));
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot list the boards", e);
        }
        return names;
    }

    @Override
    public void delete(String name) {
        try {
            connection.setAutoCommit(false);
            try {
                deleteRows(name);
                connection.commit();
            } catch (SQLException e) {
                connection.rollback();
                throw e;
            } finally {
                connection.setAutoCommit(true);
            }
        } catch (SQLException e) {
            throw new RepositoryException("Cannot delete the board " + name, e);
        }
    }

    @Override
    public void close() {
        try {
            connection.close();
        } catch (SQLException e) {
            throw new RepositoryException("Cannot close the database", e);
        }
    }

    private void deleteRows(String name) throws SQLException {
        // vehicles first, they point to the board
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM vehicles WHERE board_name = ?")) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
        try (PreparedStatement ps = connection.prepareStatement("DELETE FROM boards WHERE name = ?")) {
            ps.setString(1, name);
            ps.executeUpdate();
        }
    }

    private void insertBoard(String name, Board board) throws SQLException {
        String sql = "INSERT INTO boards (name, row_count, col_count, human_exit, machine_exit) VALUES (?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            ps.setInt(2, board.getRows());
            ps.setInt(3, board.getCols());
            ps.setString(4, board.exitOf(Player.HUMAN).name());
            ps.setString(5, board.exitOf(Player.MACHINE).name());
            ps.executeUpdate();
        }
    }

    private void insertVehicles(String name, Board board) throws SQLException {
        String sql = "INSERT INTO vehicles (board_name, vehicle_id, top_row, left_col, length, horizontal, is_out)"
                + " VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            for (Vehicle v : board.getVehicles()) {
                ps.setString(1, name);
                ps.setString(2, String.valueOf(v.getId()));
                ps.setInt(3, v.getRow());
                ps.setInt(4, v.getCol());
                ps.setInt(5, v.getLength());
                ps.setInt(6, v.isHorizontal() ? 1 : 0);
                ps.setInt(7, v.isOut() ? 1 : 0);
                ps.executeUpdate();
            }
        }
    }

    private List<Vehicle> loadVehicles(String name) throws SQLException {
        String sql = "SELECT vehicle_id, top_row, left_col, length, horizontal, is_out"
                + " FROM vehicles WHERE board_name = ? ORDER BY vehicle_id";
        List<Vehicle> vehicles = new ArrayList<>();
        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, name);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    vehicles.add(new Vehicle(
                            rs.getString("vehicle_id").charAt(0),
                            rs.getInt("top_row"),
                            rs.getInt("left_col"),
                            rs.getInt("length"),
                            rs.getInt("horizontal") == 1,
                            rs.getInt("is_out") == 1));
                }
            }
        }
        return vehicles;
    }
}
