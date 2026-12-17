package uno.model;

import org.junit.jupiter.api.Test;

import java.util.Random;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DeckFactoryTest {

    @Test
    void shouldCreateSameDeckWithSameSeed() {
        Deck deck1 = DeckFactory.createStandardDeck(new Random(12345));
        Deck deck2 = DeckFactory.createStandardDeck(new Random(12345));

        List<Card> cards1 = deck1.getCards();
        List<Card> cards2 = deck2.getCards();

        assertEquals(cards1.size(), cards2.size());

        for (int i = 0; i < cards1.size(); i++) {
            assertEquals(cards1.get(i).getColor(), cards2.get(i).getColor());
            assertEquals(cards1.get(i).getValue(), cards2.get(i).getValue());
        }
    }
}
