package uno.effects;

import uno.model.CardColor;

import java.util.Optional;

/**
 * Эффект обычной карты, не изменяющий состояние игры.
 */
public final class NoEffect implements CardEffect {

    /**
     * Не выполняет дополнительных действий в игре.
     *
     * @param game объект с игровыми действиями
     * @param chosenColor выбранный цвет
     */
    @Override
    public void apply(GameActions game,
                      Optional<CardColor> chosenColor) {
    }
}