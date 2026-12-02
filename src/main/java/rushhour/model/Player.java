package rushhour.model;

public enum Player {
    HUMAN('A'),
    MACHINE('B');

    private final char heroId;

    Player(char heroId) {
        this.heroId = heroId;
    }

    public char heroId() {
        return heroId;
    }

    public Player opponent() {
        return this == HUMAN ? MACHINE : HUMAN;
    }
}
