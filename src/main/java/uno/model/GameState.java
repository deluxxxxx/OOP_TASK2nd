package uno.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Хранит текущее состояние игры:
 * список игроков, колоду, стопку сброса,
 * направление и текущий цвет.
 */
public class GameState {
    private final List<Player> players;
    private final Deck deck;
    private final DiscardPile discardPile;

    private int currentPlayerIndex;
    private Direction direction;
    private CardColor currentColor;

    /**
     * Создаёт начальное состояние игры.
     *
     * @param players список игроков
     * @param deck игровая колода
     * @param discardPile стопка сброшенных карт
     */
    public GameState(List<Player> players, Deck deck, DiscardPile discardPile) {
        if (players == null || players.size() < 2) {
            throw new IllegalArgumentException(
                    "Для игры необходимо минимум два игрока"
            );
        }

        if (deck == null || discardPile == null) {
            throw new IllegalArgumentException(
                    "Колода и стопка сброса не могут быть null"
            );
        }

        this.players = new ArrayList<>(players);
        this.deck = deck;
        this.discardPile = discardPile;

        this.currentPlayerIndex = 0;
        this.direction = Direction.CLOCKWISE;
        this.currentColor = null;
    }

    /**
     * Возвращает список игроков.
     *
     * @return список игроков
     */
    public List<Player> getPlayers() {
        return List.copyOf(players);
    }

    /**
     * Возвращает игровую колоду.
     *
     * @return колода
     */
    public Deck getDeck() {
        return deck;
    }

    /**
     * Возвращает стопку сброса.
     *
     * @return стопка сброса
     */
    public DiscardPile getDiscardPile() {
        return discardPile;
    }

    /**
     * Возвращает игрока, чей сейчас ход.
     *
     * @return текущий игрок
     */
    public Player getCurrentPlayer() {
        return players.get(currentPlayerIndex);
    }

    /**
     * Возвращает индекс текущего игрока в списке игроков.
     *
     * @return индекс текущего игрока
     */
    public int getCurrentPlayerIndex() {
        return currentPlayerIndex;
    }

    /**
     * Возвращает текущее направление игры.
     *
     * @return направление хода
     */
    public Direction getDirection() {
        return direction;
    }

    /**
     * Возвращает цвет, который действует в данный момент.
     *
     * @return текущий цвет
     */
    public CardColor getCurrentColor() {
        return currentColor;
    }

    /**
     * Устанавливает текущий цвет игры.
     *
     * @param color новый текущий цвет
     */
    public void setCurrentColor(CardColor color) {
        if (color == null) {
            throw new IllegalArgumentException("Цвет не может быть null");
        }

        this.currentColor = color;
    }

    /**
     * Изменяет направление игры на противоположное.
     */
    public void reverseDirection() {
        direction = direction.reverse();
    }

    /**
     * Перемещает ход к следующему игроку с учётом направления игры.
     */
    public void moveToNextPlayer() {
        currentPlayerIndex += direction == Direction.CLOCKWISE ? 1 : -1;

        if (currentPlayerIndex >= players.size()) {
            currentPlayerIndex = 0;
        }

        if (currentPlayerIndex < 0) {
            currentPlayerIndex = players.size() - 1;
        }
    }

    /**
     * Пропускает следующего игрока и передаёт ход через одного игрока.
     */
    public void skipNextPlayer() {
        moveToNextPlayer();
        moveToNextPlayer();
    }

    /**
     * Проверяет, есть ли указанная карта в руке текущего игрока.
     *
     * @param card проверяемая карта
     * @return true, если карта принадлежит текущему игроку
     */
    public boolean currentPlayerHasCard(Card card) {
        return getCurrentPlayer().getHand().getCards().contains(card);
    }

    /**
     * Возвращает следующего игрока с учётом текущего направления игры.
     *
     * @return следующий игрок
     */
    public Player getNextPlayer() {
        int nextIndex = currentPlayerIndex
                + (direction == Direction.CLOCKWISE ? 1 : -1);

        if (nextIndex >= players.size()) {
            nextIndex = 0;
        }

        if (nextIndex < 0) {
            nextIndex = players.size() - 1;
        }

        return players.get(nextIndex);
    }

    /**
     * Восстанавливает параметры текущего хода.
     *
     * @param playerIndex индекс текущего игрока
     * @param direction направление игры
     * @param color текущий цвет
     */
    public void restoreTurnState(
            int playerIndex,
            Direction direction,
            CardColor color
    ) {
        if (playerIndex < 0 || playerIndex >= players.size()) {
            throw new IllegalArgumentException(
                    "Некорректный индекс текущего игрока"
            );
        }

        if (direction == null || color == null) {
            throw new IllegalArgumentException(
                    "Параметры хода не могут быть null"
            );
        }

        this.currentPlayerIndex = playerIndex;
        this.direction = direction;
        this.currentColor = color;
    }
}