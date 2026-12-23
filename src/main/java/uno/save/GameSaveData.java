package uno.save;

import uno.model.CardColor;
import uno.model.CardValue;
import uno.model.Direction;
import uno.model.Game;
import java.util.Map;

import java.util.List;

/**
 * Хранит данные игровой партии для сохранения и загрузки.
 *
 * @param players игроки и их карты
 * @param deckCards карты, оставшиеся в колоде
 * @param discardCards карты в стопке сброса
 * @param currentPlayerIndex индекс текущего игрока
 * @param direction направление игры
 * @param currentColor текущий цвет
 * @param skipNextPlayer признак пропуска следующего игрока
 * @param pendingUnoPlayerIndex индекс игрока, ожидающего объявления UNO
 * @param pendingDrawTwo количество карт, накопленных для штрафа +2
 * @param pendingWildDrawFourPlayerIndex индекс игрока, положившего карту +4
 * @param pendingWildDrawFourChallenge признак возможности оспаривания карты +4
 */
public record GameSaveData(
        List<PlayerData> players,
        List<CardData> deckCards,
        List<CardData> discardCards,
        int currentPlayerIndex,
        Direction direction,
        CardColor currentColor,
        boolean skipNextPlayer,
        Integer pendingUnoPlayerIndex,
        int pendingDrawTwo,
        Integer pendingWildDrawFourPlayerIndex,
        boolean pendingWildDrawFourChallenge,
        Map<String, Game.PlayerCounters> playerCounters
) {

    /**
     * Данные одного игрока.
     *
     * @param name имя игрока
     * @param cards карты игрока
     */
    public record PlayerData(
            String name,
            List<CardData> cards
    ) {}

    /**
     * Данные одной карты.
     *
     * @param color цвет карты
     * @param value значение карты
     */
    public record CardData(
            CardColor color,
            CardValue value
    ) {}
}
