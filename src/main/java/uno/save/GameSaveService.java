
package uno.save;

import com.fasterxml.jackson.databind.ObjectMapper;
import uno.model.*;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Сохраняет игру в JSON и восстанавливает её из файла.
 */
public class GameSaveService {

    private final ObjectMapper objectMapper = new ObjectMapper();

    /**
     * Сохраняет текущее состояние игры в файл.
     *
     * @param game текущая игра
     * @param path путь к файлу
     * @throws IOException если произошла ошибка записи
     */
    public void save(Game game, Path path) throws IOException {
        GameState state = game.getState();

        List<GameSaveData.PlayerData> players = new ArrayList<>();

        for (Player player : state.getPlayers()) {
            List<GameSaveData.CardData> cards =
                    convertCards(player.getHand().getCards());

            players.add(new GameSaveData.PlayerData(
                    player.getName(),
                    cards
            ));
        }

        List<GameSaveData.CardData> deckCards =
                convertCards(state.getDeck().getCards());

        List<GameSaveData.CardData> discardCards =
                convertCards(state.getDiscardPile().getCards());

        Player pendingPlayer = game.getPendingUnoPlayer();

        Integer pendingIndex = pendingPlayer == null
                ? null
                : state.getPlayers().indexOf(pendingPlayer);

        GameSaveData data = new GameSaveData(
                players,
                deckCards,
                discardCards,
                state.getCurrentPlayerIndex(),
                state.getDirection(),
                state.getCurrentColor(),
                game.isSkipNextPlayer(),
                pendingIndex
        );

        objectMapper.writeValue(path.toFile(), data);
    }

    /**
     * Загружает игру из JSON-файла.
     *
     * @param path путь к файлу
     * @return восстановленная игра
     * @throws IOException если произошла ошибка чтения
     */
    public Game load(Path path) throws IOException {
        GameSaveData data = objectMapper.readValue(
                path.toFile(),
                GameSaveData.class
        );

        if (data.players() == null || data.players().size() < 2) {
            throw new IllegalArgumentException(
                    "В сохранении должно быть минимум два игрока"
            );
        }

        List<Player> players = new ArrayList<>();

        for (GameSaveData.PlayerData playerData : data.players()) {
            Player player = new Player(playerData.name());

            for (GameSaveData.CardData cardData : playerData.cards()) {
                player.getHand().addCard(CardFactory.createCard(cardData));
            }

            players.add(player);
        }

        Deck deck = new Deck(new Random());

        for (GameSaveData.CardData cardData : data.deckCards()) {
            deck.addCard(CardFactory.createCard(cardData));
        }

        DiscardPile discardPile = new DiscardPile();

        for (GameSaveData.CardData cardData : data.discardCards()) {
            discardPile.addCard(CardFactory.createCard(cardData));
        }

        GameState state = new GameState(players, deck, discardPile);

        state.restoreTurnState(
                data.currentPlayerIndex(),
                data.direction(),
                data.currentColor()
        );

        Game game = new Game(state);

        Player pendingPlayer = null;

        if (data.pendingUnoPlayerIndex() != null) {
            int index = data.pendingUnoPlayerIndex();

            if (index < 0 || index >= players.size()) {
                throw new IllegalArgumentException(
                        "Некорректный индекс игрока UNO"
                );
            }

            pendingPlayer = players.get(index);
        }

        game.restoreGameFlags(
                data.skipNextPlayer(),
                pendingPlayer
        );

        return game;
    }

    /**
     * Преобразует карты в формат для сохранения.
     *
     * @param cards список карт
     * @return данные карт
     */
    private List<GameSaveData.CardData> convertCards(List<Card> cards) {
        List<GameSaveData.CardData> result = new ArrayList<>();

        for (Card card : cards) {
            result.add(new GameSaveData.CardData(
                    card.getColor().orElse(null),
                    card.getValue()
            ));
        }

        return result;
    }
}
