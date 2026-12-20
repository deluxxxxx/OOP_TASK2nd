package uno.effects;

import uno.model.CardColor;

/**
 * Определяет действия, которые могут выполнять эффекты игровых карт.
 */
public interface GameActions {

    /**
     * Пропускает ход следующего игрока.
     */
    void skipNextPlayer();

    /**
     * Изменяет направление хода игры на противоположное.
     */
    void reverseDirection();

    /**
     * Заставляет текущего игрока взять указанное количество карт.
     *
     * @param count количество карт
     */
    void drawCards(int count);

    /**
     * Изменяет текущий цвет игры.
     *
     * @param color новый цвет игры
     */
    void changeColor(CardColor color);

    /**
     * Увеличивает накопленный штраф за карты «Возьми две».
     */
    void addDrawTwoPenalty();
}