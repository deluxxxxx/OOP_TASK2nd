package uno.effects;

import uno.model.CardColor;

import java.util.Optional;
import java.util.Objects;

/**
 * Эффект смены цвета и взятия четырёх карт следующим игроком.
 */
public final class WildDrawFourEffect implements CardEffect {

    /**
     * Устанавливает выбранный цвет и заставляет следующего игрока
     * взять четыре карты.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет
     */
    @Override
    public void apply(GameActions game,
                      Optional<CardColor> chosenColor) {

        Objects.requireNonNull(game);
        Objects.requireNonNull(chosenColor);

        CardColor color = chosenColor.orElseThrow(
                () -> new IllegalArgumentException(
                        "Необходимо выбрать цвет"
                )
        );

        game.changeColor(color);
        game.drawCards(4);
    }
}