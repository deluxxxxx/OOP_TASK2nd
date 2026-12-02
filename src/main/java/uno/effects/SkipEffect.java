package uno.effects;

import uno.model.CardColor;
import java.util.Optional;

/**
 * Эффект пропуска хода следующего игрока.
 */
public final class SkipEffect implements CardEffect {

    /**
     * Устанавливает пропуск хода следующего игрока.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет
     */
    @Override
    public void apply(GameActions game,
                      Optional<CardColor> chosenColor) {
        game.skipNextPlayer();
    }
}