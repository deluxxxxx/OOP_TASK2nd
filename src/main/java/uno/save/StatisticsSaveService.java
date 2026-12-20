package uno.save;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import uno.model.GameStatistics;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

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
     * Результат одной завершённой партии.
     *
     * @param winnerName имя победителя
     * @param score количество очков победителя
     */
    public record GameResult(String winnerName, int score) {
    }

    /**
     * Загружает статистику из файла.
     *
     * @param path путь к файлу статистики
     * @return загруженная статистика
     * @throws IOException если произошла ошибка чтения файла
     */
    public GameStatistics load(Path path) throws IOException {
        GameStatistics statistics = new GameStatistics();

        if (!Files.exists(path)) {
            return statistics;
        }

        List<GameResult> results = mapper.readValue(
                path.toFile(),
                new TypeReference<List<GameResult>>() {}
        );

        for (GameResult result : results) {
            statistics.recordGame(
                    result.winnerName(),
                    result.score()
            );
        }

        return statistics;
    }

    /**
     * Добавляет результат партии в файл.
     *
     * @param path путь к файлу статистики
     * @param winnerName имя победителя
     * @param score количество очков победителя
     * @throws IOException если произошла ошибка записи или чтения файла
     */
    public void saveResult(
            Path path,
            String winnerName,
            int score
    ) throws IOException {

        List<GameResult> results = new ArrayList<>();

        if (Files.exists(path)) {
            results = mapper.readValue(
                    path.toFile(),
                    new TypeReference<List<GameResult>>() {}
            );
        }

        results.add(new GameResult(winnerName, score));

        mapper.writerWithDefaultPrettyPrinter()
                .writeValue(path.toFile(), results);
    }
}
