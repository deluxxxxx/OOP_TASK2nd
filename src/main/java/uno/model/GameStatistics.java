
package uno.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Хранит общую статистику завершённых партий.
 */
public class GameStatistics {

    /**
     * Статистика игрока за одну партию.
     *
     * @param playedCards количество сыгранных карт
     * @param drawnCards количество взятых карт
     * @param unoCalls количество объявлений UNO
     */
    public record PlayerGameStats(
            int playedCards,
            int drawnCards,
            int unoCalls
    ) {
    }

    /**
     * Результат одной завершённой партии.
     *
     * @param winnerName имя победителя
     * @param score количество очков победителя
     * @param dateTime дата и время завершения
     * @param playerStats статистика игроков за партию
     */
    public record GameResult(
            String winnerName,
            int score,
            String dateTime,
            Map<String, PlayerGameStats> playerStats
    ) {
    }

    private static class PlayerTotals {
        private int wins;
        private int totalScore;
        private int playedCards;
        private int drawnCards;
        private int unoCalls;
    }

    private int totalGames;

    private final Map<String, PlayerTotals> players = new HashMap<>();
    private final List<GameResult> history = new ArrayList<>();

    /**
     * Добавляет результат завершённой партии.
     *
     * @param result результат партии
     */
    public void recordGame(GameResult result) {
        if (result == null
                || result.winnerName() == null
                || result.winnerName().isBlank()
                || result.score() < 0) {
            throw new IllegalArgumentException("Некорректный результат партии");
        }

        totalGames++;

        PlayerTotals winner = players.computeIfAbsent(
                result.winnerName(),
                key -> new PlayerTotals()
        );

        winner.wins++;
        winner.totalScore += result.score();

        if (result.playerStats() != null) {
            result.playerStats().forEach((name, stats) -> {
                if (name == null || name.isBlank() || stats == null) {
                    return;
                }

                PlayerTotals totals = players.computeIfAbsent(
                        name,
                        key -> new PlayerTotals()
                );

                totals.playedCards += stats.playedCards();
                totals.drawnCards += stats.drawnCards();
                totals.unoCalls += stats.unoCalls();
            });
        }

        history.add(result);

        if (history.size() > 10) {
            history.remove(0);
        }
    }
    /**
     * Добавляет результат партии по имени победителя и количеству очков.
     *
     * @param winnerName имя победителя
     * @param score количество очков
     */
    public void recordGame(String winnerName, int score) {
        recordGame(new GameResult(
                winnerName,
                score,
                "",
                Collections.emptyMap()
        ));
    }

    /**
     * Возвращает количество завершённых партий.
     *
     * @return количество партий
     */
    public int getTotalGames() {
        return totalGames;
    }

    /**
     * Возвращает количество побед игрока.
     *
     * @param playerName имя игрока
     * @return количество побед
     */
    public int getWins(String playerName) {
        return getPlayer(playerName).wins;
    }

    /**
     * Возвращает процент побед игрока.
     *
     * @param playerName имя игрока
     * @return процент побед
     */
    public double getWinRate(String playerName) {
        if (totalGames == 0) {
            return 0;
        }

        return getWins(playerName) * 100.0 / totalGames;
    }

    /**
     * Возвращает общее количество очков игрока.
     *
     * @param playerName имя игрока
     * @return количество очков
     */
    public int getTotalScore(String playerName) {
        return getPlayer(playerName).totalScore;
    }

    /**
     * Возвращает среднее количество очков за победу.
     *
     * @param playerName имя игрока
     * @return среднее количество очков
     */
    public double getAverageScore(String playerName) {
        PlayerTotals player = getPlayer(playerName);

        if (player.wins == 0) {
            return 0;
        }

        return (double) player.totalScore / player.wins;
    }

    /**
     * Возвращает количество сыгранных карт.
     *
     * @param playerName имя игрока
     * @return количество карт
     */
    public int getPlayedCards(String playerName) {
        return getPlayer(playerName).playedCards;
    }

    /**
     * Возвращает количество взятых карт.
     *
     * @param playerName имя игрока
     * @return количество карт
     */
    public int getDrawnCards(String playerName) {
        return getPlayer(playerName).drawnCards;
    }

    /**
     * Возвращает количество объявлений UNO.
     *
     * @param playerName имя игрока
     * @return количество объявлений
     */
    public int getUnoCalls(String playerName) {
        return getPlayer(playerName).unoCalls;
    }

    /**
     * Возвращает таблицу побед.
     *
     * @return неизменяемая таблица побед
     */
    public Map<String, Integer> getWinsTable() {
        Map<String, Integer> result = new HashMap<>();

        players.forEach((name, totals) ->
                result.put(name, totals.wins)
        );

        return Collections.unmodifiableMap(result);
    }

    /**
     * Возвращает историю последних партий.
     *
     * @return неизменяемый список результатов
     */
    public List<GameResult> getHistory() {
        return Collections.unmodifiableList(history);
    }

    private PlayerTotals getPlayer(String playerName) {
        return players.computeIfAbsent(
                playerName,
                key -> new PlayerTotals()
        );
    }
}
