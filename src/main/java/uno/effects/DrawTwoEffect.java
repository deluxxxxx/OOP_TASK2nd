package uno.effects;

import uno.model.CardColor;

import java.util.Optional;

/**
 * Эффект, заставляющий следующего игрока взять две карты.
 */
public final class DrawTwoEffect implements CardEffect {

    /**
     * Заставляет следующего игрока взять две карты.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет
     */
    @Override
    public void apply(GameActions game,
                      Optional<CardColor> chosenColor) {
        game.drawCards(2);
    }
}