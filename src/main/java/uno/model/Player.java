package uno.model;

/**
 * Представляет участника игры.
 * Хранит имя игрока и его руку с картами.
 */

public class Player {
    private final String name;
    private final Hand hand;

    /**
     * Создаёт игрока с указанным именем.
     *
     * @param name имя игрока
     */
    public Player(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Имя игрока не может быть пустым");
        }

        this.name = name;
        this.hand = new Hand();
    }

    /**
     * Возвращает имя игрока.
     *
     * @return имя игрока
     */
    public String getName() {
        return name;
    }

    /**
     * Возвращает руку игрока.
     *
     * @return рука игрока
     */
    public Hand getHand() {
        return hand;
    }
}