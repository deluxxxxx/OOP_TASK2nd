package uno.model;

import uno.effects.GameActions;
import java.util.Optional;
import java.util.HashMap;
import java.util.Map;

/**
 * Управляет игровым процессом.
 * Объединяет состояние игры, обработку ходов, эффекты карт
 * и проверку завершения партии.
 */
public class Game implements GameActions {

    private final GameState state;
    private boolean skipNextPlayer = false;
    private Player pendingUnoPlayer;
    private int pendingDrawTwo;
    private Player pendingWildDrawFourPlayer;
    private boolean pendingWildDrawFourChallenge;

    /**
     * Счётчики действий одного игрока за текущую партию.
     *
     * @param playedCards сыгранные карты
     * @param drawnCards взятые карты
     * @param unoCalls объявления UNO
     */
    public record PlayerCounters(
            int playedCards,
            int drawnCards,
            int unoCalls
    ) {
    }

    private static class MutablePlayerCounters {
        private int playedCards;
        private int drawnCards;
        private int unoCalls;

        private PlayerCounters toRecord() {
            return new PlayerCounters(
                    playedCards,
                    drawnCards,
                    unoCalls
            );
        }
    }

    private final Map<String, MutablePlayerCounters> playerCounters =
            new HashMap<>();

    private MutablePlayerCounters countersFor(Player player) {
        return playerCounters.computeIfAbsent(
                player.getName(),
                key -> new MutablePlayerCounters()
        );
    }

    /**
     * Создаёт игру с заданным начальным состоянием.
     *
     * @param state начальное состояние игры
     * @throws IllegalArgumentException если состояние равно null
     */
    public Game(GameState state) {
        if (state == null) {
            throw new IllegalArgumentException(
                    "Состояние игры не может быть null"
            );
        }

        this.state = state;
    }

    /**
     * Возвращает текущее состояние игры.
     *
     * @return текущее состояние игры
     */
    public GameState getState() {
        return state;
    }

    /**
     * Раздаёт каждому игроку начальное количество карт
     * и начинает формирование стопки сброса.
     */
    public void dealCards() {
        Deck deck = state.getDeck();

        if (deck.size() < state.getPlayers().size() * 7 + 1) {
            throw new IllegalStateException(
                    "Недостаточно карт для раздачи"
            );
        }

        for (int i = 0; i < 7; i++) {
            for (Player player : state.getPlayers()) {
                player.getHand().addCard(deck.drawCard());
            }
        }

        Card firstCard = deck.drawCard();
        state.getDiscardPile().addCard(firstCard);

        if (firstCard.getColor().isPresent()) {
            state.setCurrentColor(firstCard.getColor().get());
        } else {
            state.setCurrentColor(CardColor.RED);
        }
    }

    /**
     * Выполняет розыгрыш карты текущим игроком.
     * Проверяет допустимость хода, применяет эффект карты
     * и обновляет состояние игры.
     *
     * @param card разыгрываемая карта
     * @param chosenColor выбранный цвет для карты смены цвета
     */
    public void playCard(Card card, CardColor chosenColor) {

        if (card == null) {
            throw new IllegalArgumentException(
                    "Карта не может быть null"
            );
        }

        if (isFinished()) {
            throw new IllegalStateException(
                    "Игра уже завершена"
            );
        }

        Player player = state.getCurrentPlayer();

        if (!player.getHand().getCards().contains(card)) {
            throw new IllegalArgumentException(
                    "У игрока нет такой карты"
            );
        }

        if (pendingDrawTwo > 0
                && card.getValue() != CardValue.DRAW_TWO) {
            throw new IllegalArgumentException(
                    "Во время штрафа можно положить только карту +2"
            );
        }

        if (!GameRules.isLegalMove(card, state)) {
            throw new IllegalArgumentException(
                    "Эту карту нельзя положить"
            );
        }

        if (card.getValue().isWild() && chosenColor == null) {
            throw new IllegalArgumentException(
                    "Необходимо выбрать цвет"
            );
        }

        if (pendingUnoPlayer != null && pendingUnoPlayer != player) {
            pendingUnoPlayer = null;
        }

        if (card.getValue() == CardValue.WILD_DRAW_FOUR) {
            pendingWildDrawFourPlayer = player;

            CardColor currentColor = state.getCurrentColor();

            pendingWildDrawFourChallenge =
                    player.getHand().getCards().stream()
                            .filter(c -> c != card)
                            .anyMatch(c -> c.getColor().orElse(null) == currentColor);
        }

        countersFor(player).playedCards++;
        player.getHand().removeCard(card);
        state.getDiscardPile().addCard(card);

        if (!card.getValue().isWild()) {
            state.setCurrentColor(card.getColor().orElseThrow());
        }

        card.applyEffect(this, Optional.ofNullable(chosenColor));

        if (player.getHand().isEmpty()) {
            pendingUnoPlayer = null;
            return;
        }

        if (player.getHand().size() == 1) {
            pendingUnoPlayer = player;
        }

        state.moveToNextPlayer();

        if (skipNextPlayer) {
            state.moveToNextPlayer();
            skipNextPlayer = false;
        }
    }

    /**
     * Позволяет текущему игроку взять карту из колоды.
     *
     * @return взятая карта
     */
    public Card drawCard() {

        if (isFinished()) {
            throw new IllegalStateException(
                    "Игра уже завершена"
            );
        }

        Player player = state.getCurrentPlayer();

        Card card = drawFromDeck();
        player.getHand().addCard(card);
        countersFor(player).drawnCards++;

        return card;
    }

    /**
     * Устанавливает пропуск хода следующего игрока.
     */
    @Override
    public void skipNextPlayer() {
        skipNextPlayer = true;
    }

    /**
     * Изменяет направление хода игры на противоположное.
     */
    @Override
    public void reverseDirection() {

        if (state.getPlayers().size() == 2) {
            skipNextPlayer = true;
        } else {
            state.reverseDirection();
        }
    }

    /**
     * Заставляет текущего игрока взять указанное количество карт.
     *
     * @param count количество карт
     */
    /**
     * Возвращает размер накопленного штрафа +2.
     *
     * @return количество карт для штрафа
     */
    public int getPendingDrawTwo() {
        return pendingDrawTwo;
    }

    /**
     * Добавляет две карты к накопленному штрафу.
     */
    public void addDrawTwoPenalty() {
        pendingDrawTwo += 2;
    }

    /**
     * Заставляет текущего игрока принять накопленный штраф.
     */
    public void acceptDrawTwoPenalty() {
        if (pendingDrawTwo <= 0) {
            throw new IllegalStateException("Нет накопленного штрафа");
        }

        Player player = state.getCurrentPlayer();

        for (int i = 0; i < pendingDrawTwo; i++) {
            player.getHand().addCard(drawFromDeck());
            countersFor(player).drawnCards++;
        }

        pendingDrawTwo = 0;
        state.moveToNextPlayer();
    }

    @Override
    public void drawCards(int count) {

        if (count <= 0) {
            throw new IllegalArgumentException(
                    "Количество карт должно быть положительным"
            );
        }

        Player player = state.getNextPlayer();

        for (int i = 0; i < count; i++) {
            player.getHand().addCard(drawFromDeck());
            countersFor(player).drawnCards++;
        }

        skipNextPlayer = true;
    }

    /**
     * Изменяет текущий цвет игры.
     *
     * @param color новый цвет
     */
    @Override
    public void changeColor(CardColor color) {

        if (color == null) {
            throw new IllegalArgumentException(
                    "Цвет не может быть null"
            );
        }

        state.setCurrentColor(color);
    }

    /**
     * Берёт карту из колоды.
     * Если колода пуста, восстанавливает её из стопки сброса.
     */
    private Card drawFromDeck() {

        Deck deck = state.getDeck();
        DiscardPile discardPile = state.getDiscardPile();

        if (deck.isEmpty()) {

            if (discardPile.size() <= 1) {
                throw new IllegalStateException(
                        "Нет карт для восстановления колоды"
                );
            }

            Card topCard = discardPile.takeTopCard();

            while (!discardPile.isEmpty()) {
                deck.addCard(discardPile.takeTopCard());
            }

            discardPile.addCard(topCard);
            deck.shuffle();
        }

        return deck.drawCard();
    }

    /**
     * Игрок объявляет UNO.
     *
     * @param player игрок, объявляющий UNO
     */
    public void callUno(Player player) {

        if (player == null || player != pendingUnoPlayer) {
            throw new IllegalArgumentException(
                    "Этот игрок не должен объявлять UNO"
            );
        }
        countersFor(player).unoCalls++;
        pendingUnoPlayer = null;
    }

    /**
     * Другой игрок ловит нарушителя правила UNO.
     *
     * @param catcher игрок, который ловит нарушителя
     */
    public void catchUno(Player catcher) {

        if (pendingUnoPlayer == null) {
            throw new IllegalStateException(
                    "Сейчас никто не нарушил правило UNO"
            );
        }

        if (catcher == null || catcher == pendingUnoPlayer) {
            throw new IllegalArgumentException(
                    "Нельзя поймать самого себя"
            );
        }

        if (catcher != state.getCurrentPlayer()) {
            throw new IllegalArgumentException(
                    "Поймать нарушителя может только текущий игрок"
            );
        }

        Player offender = pendingUnoPlayer;

        for (int i = 0; i < 2; i++) {
            offender.getHand().addCard(drawFromDeck());
            countersFor(offender).drawnCards++;
        }

        pendingUnoPlayer = null;
    }

    /**
     * Возвращает игрока, который должен объявить UNO.
     *
     * @return игрок, ожидающий объявления UNO, или null, если такого игрока нет
     */
    public Player getPendingUnoPlayer() {
        return pendingUnoPlayer;
    }

    /**
     * Проверяет, закончилась ли партия.
     *
     * @return true, если один из игроков избавился от всех карт
     */
    public boolean isFinished() {

        for (Player player : state.getPlayers()) {
            if (player.getHand().isEmpty()) {
                return true;
            }
        }

        return false;
    }

    /**
     * Возвращает победителя партии.
     *
     * @return победитель или null, если партия ещё не завершена
     */
    public Player getWinner() {

        for (Player player : state.getPlayers()) {
            if (player.getHand().isEmpty()) {
                return player;
            }
        }

        return null;
    }

    /**
     * Подсчитывает очки победителя по картам остальных игроков.
     *
     * @return количество набранных победителем очков
     */
    public int calculateWinnerScore() {

        if (!isFinished()) {
            throw new IllegalStateException(
                    "Игра ещё не закончена"
            );
        }

        Player winner = getWinner();
        int score = 0;

        for (Player player : state.getPlayers()) {

            if (player != winner) {
                for (Card card : player.getHand().getCards()) {
                    score += card.getValue().getPoints();
                }
            }
        }

        return score;
    }
    /**
     * Завершает ход текущего игрока без выкладывания карты.
     */
    public void passTurn() {
        if (isFinished()) {
            throw new IllegalStateException("Игра уже завершена");
        }

        state.moveToNextPlayer();
    }

    /**
     * Проверяет, есть ли у текущего игрока допустимый ход.
     *
     * @return true, если игрок может выложить хотя бы одну карту
     */
    public boolean hasLegalMove() {

        Player player = state.getCurrentPlayer();

        for (Card card : player.getHand().getCards()) {

            if (pendingDrawTwo > 0) {
                if (card.getValue() == CardValue.DRAW_TWO) {
                    return true;
                }
            } else if (GameRules.isLegalMove(card, state)) {
                return true;
            }
        }

        return false;
    }

    /**
     * Завершает возможность поймать игрока,
     * забывшего объявить UNO.
     */
    public void expireUnoOpportunity() {
        pendingUnoPlayer = null;
    }

    /**
     * Возвращает состояние пропуска следующего игрока.
     *
     * @return true, если следующий игрок должен быть пропущен
     */
    public boolean isSkipNextPlayer() {
        return skipNextPlayer;
    }

    /**
     * Восстанавливает дополнительные параметры игры.
     *
     * @param skipNextPlayer нужно ли пропустить следующего игрока
     * @param pendingUnoPlayer игрок, ожидающий объявления UNO
     */
    public void restoreGameFlags(
            boolean skipNextPlayer,
            Player pendingUnoPlayer
    ) {
        this.skipNextPlayer = skipNextPlayer;
        this.pendingUnoPlayer = pendingUnoPlayer;
    }

    /**
     * Восстанавливает накопленный штраф +2 при загрузке игры.
     *
     * @param pendingDrawTwo количество накопленных карт
     */
    public void restorePendingDrawTwo(int pendingDrawTwo) {
        if (pendingDrawTwo < 0 || pendingDrawTwo % 2 != 0) {
            throw new IllegalArgumentException(
                    "Некорректный накопленный штраф"
            );
        }

        this.pendingDrawTwo = pendingDrawTwo;
    }


    /**
     * Проверяет, ожидается ли решение об оспаривании карты +4.
     *
     * @return true, если требуется принять или оспорить штраф
     */
    public boolean isWildDrawFourPending() {
        return pendingWildDrawFourPlayer != null;
    }

    /**
     * Принимает штраф +4 без оспаривания.
     */
    public void acceptWildDrawFourPenalty() {
        if (!isWildDrawFourPending()) {
            throw new IllegalStateException(
                    "Нет карты +4 для принятия штрафа"
            );
        }

        Player player = state.getCurrentPlayer();
        drawCardsToPlayer(player, 4);

        pendingWildDrawFourPlayer = null;
        pendingWildDrawFourChallenge = false;

        state.moveToNextPlayer();
    }

    /**
     * Оспаривает розыгрыш карты +4.
     *
     * @return true, если оспаривание успешно, иначе false
     */
    public boolean challengeWildDrawFour() {
        if (!isWildDrawFourPending()) {
            throw new IllegalStateException(
                    "Нет карты +4 для оспаривания"
            );
        }

        Player challenger = state.getCurrentPlayer();

        if (pendingWildDrawFourChallenge) {
            drawCardsToPlayer(pendingWildDrawFourPlayer, 4);

            pendingWildDrawFourPlayer = null;
            pendingWildDrawFourChallenge = false;

            return true;
        }

        drawCardsToPlayer(challenger, 6);

        pendingWildDrawFourPlayer = null;
        pendingWildDrawFourChallenge = false;

        state.moveToNextPlayer();

        return false;
    }

    /**
     * Добавляет указанное количество карт в руку игрока.
     */
    private void drawCardsToPlayer(Player player, int count) {
        for (int i = 0; i < count; i++) {
            player.getHand().addCard(drawFromDeck());
            countersFor(player).drawnCards++;
        }
    }

    /**
     * Возвращает игрока, положившего карту +4.
     *
     * @return игрок, положивший карту +4, или null
     */
    public Player getPendingWildDrawFourPlayer() {
        return pendingWildDrawFourPlayer;
    }

    /**
     * Проверяет, было ли нарушение правила при розыгрыше +4.
     *
     * @return true, если у игрока была карта текущего цвета
     */
    public boolean isPendingWildDrawFourChallenge() {
        return pendingWildDrawFourChallenge;
    }

    /**
     * Восстанавливает состояние оспаривания карты +4 при загрузке игры.
     *
     * @param player игрок, положивший карту +4
     * @param challenge результат проверки руки игрока
     */
    public void restorePendingWildDrawFour(
            Player player,
            boolean challenge
    ) {
        if (player == null && challenge) {
            throw new IllegalArgumentException(
                    "Некорректное состояние оспаривания +4"
            );
        }

        pendingWildDrawFourPlayer = player;
        pendingWildDrawFourChallenge = challenge;
    }

    /**
     * Возвращает счётчики действий игроков текущей партии.
     *
     * @return неизменяемая копия счётчиков
     */
    public Map<String, PlayerCounters> getPlayerCounters() {
        Map<String, PlayerCounters> result = new HashMap<>();

        playerCounters.forEach((name, counters) ->
                result.put(name, counters.toRecord())
        );

        return java.util.Collections.unmodifiableMap(result);
    }

    /**
     * Восстанавливает счётчики действий после загрузки.
     *
     * @param counters сохранённые счётчики
     */
    public void restorePlayerCounters(
            Map<String, PlayerCounters> counters
    ) {
        if (counters == null) {
            return;
        }

        for (Map.Entry<String, PlayerCounters> entry : counters.entrySet()) {
            PlayerCounters value = entry.getValue();

            if (entry.getKey() == null
                    || entry.getKey().isBlank()
                    || value == null
                    || value.playedCards() < 0
                    || value.drawnCards() < 0
                    || value.unoCalls() < 0) {
                throw new IllegalArgumentException(
                        "Некорректные счётчики игроков"
                );
            }

            MutablePlayerCounters restored = new MutablePlayerCounters();
            restored.playedCards = value.playedCards();
            restored.drawnCards = value.drawnCards();
            restored.unoCalls = value.unoCalls();

            playerCounters.put(entry.getKey(), restored);
        }
    }

}
