
package uno.model;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Хранит статистику завершённых партий.
 */
public class GameStatistics {

    private int totalGames;

    private final Map<String, Integer> wins = new HashMap<>();
    private final Map<String, Integer> totalScores = new HashMap<>();

    /**
     * Записывает результат завершённой партии.
     *
     * @param winnerName имя победителя
     * @param score количество набранных очков
     */
    public void recordGame(String winnerName, int score) {
        if (winnerName == null || winnerName.isBlank()) {
            throw new IllegalArgumentException(
                    "Имя победителя не может быть пустым"
            );
        }

        if (score < 0) {
            throw new IllegalArgumentException(
                    "Количество очков не может быть отрицательным"
            );
        }

        totalGames++;

        wins.merge(winnerName, 1, Integer::sum);
        totalScores.merge(winnerName, score, Integer::sum);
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
        return wins.getOrDefault(playerName, 0);
    }

    /**
     * Возвращает общее количество набранных очков игрока.
     *
     * @param playerName имя игрока
     * @return количество очков
     */
    public int getTotalScore(String playerName) {
        return totalScores.getOrDefault(playerName, 0);
    }

    /**
     * Возвращает таблицу побед.
     *
     * @return неизменяемая таблица побед
     */
    public Map<String, Integer> getWinsTable() {
        return Collections.unmodifiableMap(wins);
    }
}
