package uno.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляет руку игрока.
 * Хранит карты и обеспечивает операции с ними.
 */
public class Hand {
    private final List<Card> cards = new ArrayList<>();

    /**
     * Добавляет карту в руку игрока.
     *
     * @param card добавляемая карта
     */
    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        cards.add(card);
    }

    /**
     * Удаляет указанную карту из руки.
     *
     * @param card удаляемая карта
     * @return true, если карта была найдена и удалена
     */
    public boolean removeCard(Card card) {
        return cards.remove(card);
    }

    /**
     * Возвращает список карт в руке игрока.
     *
     * @return список карт
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }

    /**
     * Возвращает количество карт в руке.
     *
     * @return количество карт
     */
    public int size() {
        return cards.size();
    }

    /**
     * Проверяет, пуста ли рука игрока.
     *
     * @return true, если в руке нет карт
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }
}