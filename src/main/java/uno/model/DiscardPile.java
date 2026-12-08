package uno.model;

import java.util.ArrayList;
import java.util.List;

/**
 * Представляет стопку сброшенных карт.
 * Хранит сыгранные карты и предоставляет доступ к верхней карте.
 */
public class DiscardPile {
    private final List<Card> cards = new ArrayList<>();

    /**
     * Добавляет карту в стопку сброса.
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
     * Возвращает верхнюю карту стопки сброса без её удаления.
     *
     * @return верхняя карта
     * @throws IllegalStateException если стопка пуста
     */
    public Card getTopCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Стопка сброса пуста");
        }

        return cards.get(cards.size() - 1);
    }

    /**
     * Извлекает и возвращает верхнюю карту стопки сброса.
     *
     * @return извлечённая карта
     * @throws IllegalStateException если стопка пуста
     */
    public Card takeTopCard() {
        if (cards.isEmpty()) {
            throw new IllegalStateException("Стопка сброса пуста");
        }

        return cards.remove(cards.size() - 1);
    }

    /**
     * Проверяет, пуста ли стопка сброса.
     *
     * @return true, если стопка пуста
     */
    public boolean isEmpty() {
        return cards.isEmpty();
    }

    /**
     * Возвращает количество карт в стопке сброса.
     *
     * @return количество карт
     */
    public int size() {
        return cards.size();
    }

    /**
     * Возвращает копию списка сброшенных карт.
     *
     * @return список карт
     */
    public List<Card> getCards() {
        return List.copyOf(cards);
    }
}