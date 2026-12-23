
package uno.save;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import uno.model.GameStatistics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Сохраняет и загружает статистику завершённых партий.
 */
public class StatisticsSaveService {

    private final ObjectMapper mapper = new ObjectMapper();

    /**
     * Создаёт сервис сохранения статистики.
     */
    public StatisticsSaveService() {
    }

    /**
     * Загружает статистику из файла.
     *
     * @param path путь к файлу статистики
     * @return загруженная статистика
     * @throws IOException если произошла ошибка чтения
     */
    public GameStatistics load(Path path) throws IOException {
        GameStatistics statistics = new GameStatistics();

        if (!Files.exists(path)) {
            return statistics;
        }

        List<GameStatistics.GameResult> results = mapper.readValue(
                path.toFile(),
                new TypeReference<List<GameStatistics.GameResult>>() {}
        );

        for (GameStatistics.GameResult result : results) {
            statistics.recordGame(result);
        }

        return statistics;
    }

    /**
     * Добавляет результат партии в файл.
     *
     * @param path путь к файлу статистики
     * @param winnerName имя победителя
     * @param score количество очков победителя
     * @throws IOException если произошла ошибка чтения или записи
     */
    public void saveResult(
            Path path,
            String winnerName,
            int score
    ) throws IOException {
        saveResult(
                path,
                new GameStatistics.GameResult(
                        winnerName,
                        score,
                        LocalDateTime.now().toString(),
                        Map.of()
                )
        );
    }

    /**
     * Добавляет полный результат партии в файл.
     *
     * @param path путь к файлу статистики
     * @param result результат партии
     * @throws IOException если произошла ошибка чтения или записи
     */
    public void saveResult(
            Path path,
            GameStatistics.GameResult result
    ) throws IOException {

        List<GameStatistics.GameResult> results = new ArrayList<>();

        if (Files.exists(path)) {
            results = mapper.readValue(
                    path.toFile(),
                    new TypeReference<List<GameStatistics.GameResult>>() {}
            );
        }

        results.add(result);

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(path.toFile(), results);
    }
}
