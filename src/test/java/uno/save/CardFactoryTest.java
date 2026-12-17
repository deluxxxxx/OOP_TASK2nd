
package uno.save;

import org.junit.jupiter.api.Test;
import uno.model.*;

import static org.junit.jupiter.api.Assertions.*;

class CardFactoryTest {

    @Test
    void shouldRestoreAllCardValues() {
        for (CardValue value : CardValue.values()) {

            CardColor color = value.isWild()
                    ? null
                    : CardColor.RED;

            GameSaveData.CardData data =
                    new GameSaveData.CardData(color, value);

            Card card = CardFactory.createCard(data);

            assertEquals(value, card.getValue());

            if (value.isWild()) {
                assertTrue(card.getColor().isEmpty());
            } else {
                assertEquals(
                        color,
                        card.getColor().orElseThrow()
                );
            }
        }
    }

    @Test
    void shouldRejectNullCardData() {
        assertThrows(
                IllegalArgumentException.class,
                () -> CardFactory.createCard(null)
        );
    }

    @Test
    void shouldRejectCardWithoutValue() {
        GameSaveData.CardData data =
                new GameSaveData.CardData(CardColor.RED, null);

        assertThrows(
                IllegalArgumentException.class,
                () -> CardFactory.createCard(data)
        );
    }
}
