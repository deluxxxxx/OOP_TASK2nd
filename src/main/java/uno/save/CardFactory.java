
package uno.save;

import uno.effects.*;
import uno.model.Card;
import uno.model.CardColor;
import uno.model.CardValue;

import java.util.Optional;

/**
 * Создаёт карты при восстановлении сохранённой игры.
 */
public class CardFactory {

    /**
     * Восстанавливает карту по сохранённым данным.
     *
     * @param data данные карты
     * @return восстановленная карта
     */
    public static Card createCard(GameSaveData.CardData data) {
        if (data == null || data.value() == null) {
            throw new IllegalArgumentException(
                    "Данные карты не могут быть null"
            );
        }

        CardEffect effect = switch (data.value()) {
            case ZERO, ONE, TWO, THREE, FOUR,
                 FIVE, SIX, SEVEN, EIGHT, NINE -> new NoEffect();

            case SKIP -> new SkipEffect();
            case REVERSE -> new ReverseEffect();
            case DRAW_TWO -> new DrawTwoEffect();
            case WILD -> new WildEffect();
            case WILD_DRAW_FOUR -> new WildDrawFourEffect();
        };

        return new Card(
                Optional.ofNullable(data.color()),
                data.value(),
                effect
        );
    }
}
