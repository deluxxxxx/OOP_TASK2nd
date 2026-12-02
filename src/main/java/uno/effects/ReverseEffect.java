package uno.effects;

import uno.model.CardColor;
import java.util.Optional;

/**
 * Эффект изменения направления игры.
 */
public final class ReverseEffect implements CardEffect {

    /**
     * Изменяет направление хода на противоположное.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет
     */
    @Override
    public void apply(GameActions game,
                      Optional<CardColor> chosenColor) {
        game.reverseDirection();
    }
}
