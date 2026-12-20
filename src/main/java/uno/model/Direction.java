package uno.model;

/**
 * Направление хода игроков.
 */
public enum Direction {

    /** Ход по часовой стрелке. */
    CLOCKWISE,

    /** Ход против часовой стрелки. */
    COUNTER_CLOCKWISE;

    /**
     * Меняет направление на противоположное.
     *
     * @return противоположное направление
     */
    public Direction reverse() {
        if (this == CLOCKWISE) {
            return COUNTER_CLOCKWISE;
        }

        return CLOCKWISE;
    }
}