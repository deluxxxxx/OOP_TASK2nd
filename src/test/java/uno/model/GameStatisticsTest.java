
package uno.model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStatisticsTest {

    @Test
    void shouldRecordGame() {
        GameStatistics statistics = new GameStatistics();

        statistics.recordGame("Игрок 1", 50);

        assertEquals(1, statistics.getTotalGames());
        assertEquals(1, statistics.getWins("Игрок 1"));
        assertEquals(50, statistics.getTotalScore("Игрок 1"));
    }

    @Test
    void shouldAccumulateWinsAndScores() {
        GameStatistics statistics = new GameStatistics();

        statistics.recordGame("Игрок 1", 50);
        statistics.recordGame("Игрок 1", 30);
        statistics.recordGame("Игрок 2", 20);

        assertEquals(3, statistics.getTotalGames());
        assertEquals(2, statistics.getWins("Игрок 1"));
        assertEquals(80, statistics.getTotalScore("Игрок 1"));
        assertEquals(1, statistics.getWins("Игрок 2"));
    }

    @Test
    void shouldRejectInvalidResult() {
        GameStatistics statistics = new GameStatistics();

        assertThrows(
                IllegalArgumentException.class,
                () -> statistics.recordGame("", 10)
        );

        assertThrows(
                IllegalArgumentException.class,
                () -> statistics.recordGame("Игрок 1", -1)
        );
    }
}
