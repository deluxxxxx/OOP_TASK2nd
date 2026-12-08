package uno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/**
 * Представляет колоду игровых карт.
 * Обеспечивает добавление, перемешивание и извлечение карт.
 */
public class Deck {
    private final List<Card> cards = new ArrayList<>();
    private final Random random;

    /**
     * Создаёт пустую колоду с заданным генератором случайных чисел.
     *
     * @param random генератор случайных чисел для перемешивания
     * @throws IllegalArgumentException если генератор равен null
     */
    public Deck(Random random) {
        if (random == null) {
            throw new IllegalArgumentException("Генератор не может быть null");
        }

        this.random = random;
    }

    /**
     * Добавляет карту в колоду.
     *
     * @param card добавляемая карта
     * @throws IllegalArgumentException если карта равна null
     */
    public void addCard(Card card) {
        if (card == null) {
            throw new IllegalArgumentException("Карта не может быть null");
        }

        cards.add(card);
    }

    /**
     * Перемешивает карты в случайном порядке.
     */
    public void shuffle() {
        Collections.shuffle(cards, random);
    }

    /**
     * Извлекает и возвращает верхнюю карту колоды.
     *
     * @return извлечённая карта
     * @throws IllegalStateException если колода пуста
     */
    public Card drawCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Колода пуста");
        }

        return cards.remove(cards.size() - 1);
    }

    /**
     * Проверяет, пуста ли колода.
     *
     * @return true, если колода пуста
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Возвращает количество карт в колоде.
     *
     * @return количество карт
     */
    public int size() {
        return cards.size();
    }

    /**
     * Возвращает копию списка карт колоды.
     *
     * @return список карт
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }
}