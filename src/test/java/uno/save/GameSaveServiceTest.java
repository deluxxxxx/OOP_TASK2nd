
package uno.save;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import uno.model.*;

import java.nio.file.Path;
import java.util.List;
import java.util.Random;

import static org.junit.jupiter.api.Assertions.*;

class GameSaveServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void shouldSaveAndLoadGame() throws Exception {
        Player player1 = new Player("Иван");
        Player player2 = new Player("Алексей");

        Deck deck = new Deck(new Random());
        deck.addCard(new Card(
                java.util.Optional.of(CardColor.RED),
                CardValue.FIVE,
                new uno.effects.NoEffect()
        ));

        DiscardPile discardPile = new DiscardPile();
        discardPile.addCard(new Card(
                java.util.Optional.of(CardColor.BLUE),
                CardValue.THREE,
                new uno.effects.NoEffect()
        ));

        GameState state = new GameState(
                List.of(player1, player2),
                deck,
                discardPile
        );

        state.setCurrentColor(CardColor.BLUE);

        Game originalGame = new Game(state);

        GameSaveService service = new GameSaveService();
        Path file = tempDir.resolve("game-save.json");

        service.save(originalGame, file);
        Game loadedGame = service.load(file);

        assertEquals(
                originalGame.getState().getPlayers().size(),
                loadedGame.getState().getPlayers().size()
        );

        assertEquals(
                originalGame.getState().getCurrentColor(),
                loadedGame.getState().getCurrentColor()
        );

        assertEquals(
                originalGame.getState().getDeck().size(),
                loadedGame.getState().getDeck().size()
        );

        assertEquals(
                originalGame.getState().getDiscardPile().size(),
                loadedGame.getState().getDiscardPile().size()
        );

        assertEquals(
                originalGame.getState().getCurrentPlayer().getName(),
                loadedGame.getState().getCurrentPlayer().getName()
        );
        assertEquals(
                originalGame.getState().getDeck().getCards()
                        .stream()
                        .map(Card::getValue)
                        .toList(),
                loadedGame.getState().getDeck().getCards()
                        .stream()
                        .map(Card::getValue)
                        .toList()
        );

        assertEquals(
                originalGame.getState().getDiscardPile().getTopCard().getValue(),
                loadedGame.getState().getDiscardPile().getTopCard().getValue()
        );
    }
}
