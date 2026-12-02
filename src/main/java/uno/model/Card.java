package uno.model;

import uno.effects.CardEffect;
import uno.effects.GameActions;

import java.util.Objects;
import java.util.Optional;

/**
 * Представляет игровую карту.
 * Содержит цвет, значение и эффект, который применяется при розыгрыше.
 */
public class Card {

    private final Optional<CardColor> color;
    private final CardValue value;
    private final CardEffect effect;

    /**
     * Создаёт карту с заданными цветом, значением и эффектом.
     *
     * @param color цвет карты; для специальных карт смены цвета отсутствует
     * @param value значение карты
     * @param effect эффект, выполняемый при розыгрыше
     * @throws NullPointerException если один из аргументов равен null
     * @throws IllegalArgumentException если цвет не соответствует типу карты
     */
    public Card(Optional<CardColor> color,
                CardValue value,
                CardEffect effect) {

        this.color = Objects.requireNonNull(color);
        this.value = Objects.requireNonNull(value);
        this.effect = Objects.requireNonNull(effect);

        if (value.isWild() && color.isPresent()) {
            throw new IllegalArgumentException(
                    "У карты смены цвета не должно быть своего цвета"
            );
        }

        if (!value.isWild() && color.isEmpty()) {
            throw new IllegalArgumentException(
                    "У обычной карты должен быть цвет"
            );
        }
    }
    /**
     * Возвращает цвет карты.
     *
     * @return цвет карты или пустое значение для карты смены цвета
     */
    public Optional<CardColor> getColor() {
        return color;
    }

    /**
     * Возвращает значение карты.
     *
     * @return значение карты
     */
    public CardValue getValue() {
        return value;
    }

    /**
     * Применяет эффект карты к текущей игре.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет для карты смены цвета
     */
    public void applyEffect(GameActions game,
                            Optional<CardColor> chosenColor) {
        effect.apply(game, chosenColor);
    }

    @Override
    public String toString() {
        return color.map(Enum::name).orElse("WILD")
                + " " + value;
    }
}