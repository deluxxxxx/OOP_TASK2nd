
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

        player1.getHand().addCard(new Card(
                java.util.Optional.of(CardColor.RED),
                CardValue.SEVEN,
                new uno.effects.NoEffect()
        ));

        player2.getHand().addCard(new Card(
                java.util.Optional.of(CardColor.GREEN),
                CardValue.TWO,
                new uno.effects.NoEffect()
        ));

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

        state.restoreTurnState(
                1,
                Direction.COUNTER_CLOCKWISE,
                CardColor.BLUE
        );

        Game originalGame = new Game(state);
        originalGame.restoreGameFlags(true, player1);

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

        assertEquals(
                Direction.COUNTER_CLOCKWISE,
                loadedGame.getState().getDirection()
        );

        assertEquals(
                1,
                loadedGame.getState().getCurrentPlayerIndex()
        );

        assertEquals(
                CardValue.SEVEN,
                loadedGame.getState().getPlayers()
                        .get(0).getHand().getCards().get(0).getValue()
        );

        assertEquals(
                CardValue.TWO,
                loadedGame.getState().getPlayers()
                        .get(1).getHand().getCards().get(0).getValue()
        );

        assertTrue(loadedGame.isSkipNextPlayer());

        assertEquals(
                "Иван",
                loadedGame.getPendingUnoPlayer().getName()
        );
    }

    @Test
    void shouldRejectInvalidJson() throws Exception {
        GameSaveService service = new GameSaveService();

        Path file = tempDir.resolve("invalid-save.json");

        java.nio.file.Files.writeString(
                file,
                "{ invalid json !!!"
        );

        assertThrows(
                com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> service.load(file)
        );
    }

    @Test
    void shouldContinueGameAfterLoading() throws Exception {
        Player player1 = new Player("Иван");
        Player player2 = new Player("Алексей");

        Card firstCard = new Card(
                java.util.Optional.of(CardColor.BLUE),
                CardValue.TWO,
                new uno.effects.NoEffect()
        );

        Card secondCard = new Card(
                java.util.Optional.of(CardColor.RED),
                CardValue.FIVE,
                new uno.effects.NoEffect()
        );

        player1.getHand().addCard(firstCard);
        player1.getHand().addCard(secondCard);

        player2.getHand().addCard(new Card(
                java.util.Optional.of(CardColor.GREEN),
                CardValue.SEVEN,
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
                new Deck(new java.util.Random()),
                discardPile
        );

        state.setCurrentColor(CardColor.BLUE);

        Game originalGame = new Game(state);

        GameSaveService service = new GameSaveService();
        Path file = tempDir.resolve("continue-game.json");

        service.save(originalGame, file);

        Game loadedGame = service.load(file);

        Card cardToPlay = loadedGame.getState()
                .getCurrentPlayer()
                .getHand()
                .getCards()
                .get(0);

        loadedGame.playCard(cardToPlay, null);

        assertEquals(
                1,
                loadedGame.getState()
                        .getCurrentPlayer()
                        .getHand()
                        .size()
        );

        assertEquals(
                "Алексей",
                loadedGame.getState().getCurrentPlayer().getName()
        );
    }


}
