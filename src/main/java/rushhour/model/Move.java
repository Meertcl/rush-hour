package rushhour.model;

import java.util.Objects;

/** One move: slide a vehicle, or take a hero car off the board. */
public final class Move {
    private final char vehicleId;
    private final int distance;     // positive = right / down, negative = left / up
    private final boolean exit;     // hero car slides off the board

    private Move(char vehicleId, int distance, boolean exit) {
        this.vehicleId = vehicleId;
        this.distance = distance;
        this.exit = exit;
    }

    public static Move slide(char vehicleId, int distance) {
        return new Move(vehicleId, distance, false);
    }

    public static Move exit(char vehicleId) {
        return new Move(vehicleId, 0, true);
    }

    public char getVehicleId() {
        return vehicleId;
    }

    public int getDistance() {
        return distance;
    }

    public boolean isExit() {
        return exit;
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof Move)) {
            return false;
        }
        Move m = (Move) other;
        return vehicleId == m.vehicleId && distance == m.distance && exit == m.exit;
    }

    @Override
    public int hashCode() {
        return Objects.hash(vehicleId, distance, exit);
    }

    @Override
    public String toString() {
        if (exit) {
            return vehicleId + " out";
        }
        return vehicleId + " " + (distance > 0 ? "+" : "") + distance;
    }
}
