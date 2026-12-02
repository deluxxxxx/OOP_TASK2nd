package uno.effects;

import uno.model.CardColor;

import java.util.Optional;

/**
 * Определяет общий интерфейс для эффектов игровых карт.
 * Позволяет реализовывать разные эффекты единым способом.
 */
@FunctionalInterface
public interface CardEffect {

    /**
     * Применяет эффект карты к игре.
     *
     * @param game объект, предоставляющий игровые действия
     * @param chosenColor выбранный цвет для карты смены цвета
     */
    void apply(GameActions game, Optional<CardColor> chosenColor);
}