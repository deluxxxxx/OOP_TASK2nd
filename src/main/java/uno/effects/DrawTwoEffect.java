package uno.effects;

import java.util.Optional;
import uno.model.CardColor;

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
    public void apply(GameActions game, Optional<CardColor> chosenColor) {
        game.addDrawTwoPenalty();
    }
}