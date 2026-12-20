
package uno;

import uno.model.*;
import uno.commands.DrawCardCommand;
import uno.commands.PlayCardCommand;
import uno.commands.PassTurnCommand;
import uno.save.GameSaveService;
import uno.save.StatisticsSaveService;

import java.util.List;
import java.util.Scanner;
import java.nio.file.Path;
import java.io.IOException;

/**
 * Управляет взаимодействием пользователя с игрой через консоль.
 * Обрабатывает ввод команд и выводит информацию об игровом процессе.
 */
public class GameRunner {

    private Game game;
    private GameStatistics statistics;

    private final StatisticsSaveService statisticsSaveService =
            new StatisticsSaveService();

    private final Path statisticsPath = Path.of("statistics.json");
    private final Scanner scanner;

    private final GameSaveService saveService = new GameSaveService();
    private final Path savePath = Path.of("save.json");

    /**
     * Создаёт объект для управления консольным игровым процессом.
     *
     * @param game объект игры
     * @param scanner объект для считывания пользовательского ввода
     */
    public GameRunner(Game game, Scanner scanner) {
        this.game = game;
        this.scanner = scanner;
    }

    /**
     * Запускает игровой цикл и обеспечивает взаимодействие
     * игроков с игрой до её завершения.
     */
    public void start() {

        try {
            statistics = statisticsSaveService.load(statisticsPath);
        } catch (IOException e) {
            System.out.println(
                    "Не удалось загрузить статистику: " + e.getMessage()
            );
            statistics = new GameStatistics();
        }

        while (!game.isFinished()) {

            GameState state = game.getState();
            Player player = state.getCurrentPlayer();


            if (game.isWildDrawFourPending()) {
                System.out.println(
                        "\nПредыдущий игрок положил карту +4."
                );
                System.out.println(
                        "Вы можете оспорить его ход."
                );
                System.out.println(
                        "Оспорить? (да/нет)"
                );
                System.out.println("SAVE — сохранить игру");
                System.out.println("LOAD — загрузить игру");

                String answer = scanner.nextLine();

                if (answer.equalsIgnoreCase("SAVE")) {
                    try {
                        saveService.save(game, savePath);
                        System.out.println("Игра успешно сохранена!");
                    } catch (IOException exception) {
                        System.out.println(
                                "Ошибка сохранения: " + exception.getMessage()
                        );
                    }

                    continue;
                }

                if (answer.equalsIgnoreCase("LOAD")) {
                    try {
                        game = saveService.load(savePath);
                        System.out.println("Игра успешно загружена!");
                    } catch (IOException | IllegalArgumentException exception) {
                        System.out.println(
                                "Ошибка загрузки: " + exception.getMessage()
                        );
                    }

                    continue;
                }

                if (answer.equalsIgnoreCase("да")) {
                    boolean successful = game.challengeWildDrawFour();

                    if (successful) {
                        System.out.println(
                                "Оспаривание успешно! Предыдущий игрок берёт 4 карты."
                        );
                    } else {
                        System.out.println(
                                "Оспаривание не удалось! Вы берёте 6 карт."
                        );
                    }
                } else if (answer.equalsIgnoreCase("нет")) {
                    game.acceptWildDrawFourPenalty();

                    System.out.println(
                            "Вы приняли штраф и взяли 4 карты."
                    );
                } else {
                    System.out.println("Введите да, нет, SAVE или LOAD.");
                }

                continue;
            }

            Player pendingPlayer = game.getPendingUnoPlayer();

            if (pendingPlayer != null && pendingPlayer != player) {

                System.out.println("\nИгрок " + pendingPlayer.getName()
                        + " забыл объявить UNO!");

                System.out.println(
                        "Введите CATCH, чтобы поймать его, или Enter, чтобы пропустить:"
                );

                String answer = scanner.nextLine();

                if (answer.equalsIgnoreCase("CATCH")) {

                    game.catchUno(player);

                    System.out.println(
                            pendingPlayer.getName()
                                    + " получает штрафные 2 карты!"
                    );

                } else {
                    game.expireUnoOpportunity();
                }
            }

            System.out.println("\n======================");
            System.out.println("Ход игрока: " + player.getName());

            System.out.println("Верхняя карта: "
                    + state.getDiscardPile().getTopCard());

            System.out.println("Текущий цвет: "
                    + state.getCurrentColor());

            List<Card> cards = player.getHand().getCards();

            System.out.println("\nВаши карты:");

            for (int i = 0; i < cards.size(); i++) {
                System.out.println(i + " — " + cards.get(i));
            }

            if (game.getPendingDrawTwo() > 0) {
                System.out.println(
                        "\nНакопленный штраф: " + game.getPendingDrawTwo() + " карт."
                );
                System.out.println("Можно положить +2 или принять штраф (-1).");
            }

            boolean hasMove = game.hasLegalMove();

            if (!hasMove) {
                System.out.println("\nНет подходящих карт.");
                System.out.println("Нужно взять карту.");
            } else {
                System.out.println("\nВыберите номер карты.");
                System.out.println("-1 — взять карту.");
            }

            System.out.println("SAVE — сохранить игру");
            System.out.println("LOAD — загрузить игру");
            System.out.print("Ваш выбор: ");

            String input = scanner.nextLine();

            if (input.equalsIgnoreCase("SAVE")) {
                try {
                    saveService.save(game, savePath);
                    System.out.println("Игра успешно сохранена!");
                } catch (IOException exception) {
                    System.out.println(
                            "Ошибка сохранения: " + exception.getMessage()
                    );
                }

                continue;
            }

            if (input.equalsIgnoreCase("LOAD")) {
                try {
                    game = saveService.load(savePath);
                    System.out.println("Игра успешно загружена!");
                } catch (IOException | IllegalArgumentException exception) {
                    System.out.println(
                            "Ошибка загрузки: " + exception.getMessage()
                    );
                }

                continue;
            }

            int choice;

            try {
                choice = Integer.parseInt(input);
            } catch (NumberFormatException exception) {
                System.out.println("Введите число.");
                continue;
            }

            try {

                if (choice == -1) {

                    if (game.getPendingDrawTwo() > 0) {
                        int penalty = game.getPendingDrawTwo();

                        game.acceptDrawTwoPenalty();

                        System.out.println(
                                "Вы взяли " + penalty + " штрафных карт."
                        );

                        continue;
                    }

                    DrawCardCommand drawCommand =
                            new DrawCardCommand(game);

                    drawCommand.execute();

                    Card drawnCard = drawCommand.getDrawnCard();

                    System.out.println("Вы взяли: " + drawnCard);

                    if (GameRules.isLegalMove(drawnCard, state)) {

                        System.out.println(
                                "Эту карту можно выложить. Играть? (yes/no)"
                        );

                        String answer = scanner.nextLine();

                        if (answer.equalsIgnoreCase("yes")) {

                            CardColor chosenColor = chooseColor(drawnCard);

                            PlayCardCommand playCommand =
                                    new PlayCardCommand(
                                            game,
                                            drawnCard,
                                            chosenColor
                                    );

                            playCommand.execute();

                            handleUno(player);

                        } else {

                            new PassTurnCommand(game).execute();
                        }

                    } else {

                        System.out.println(
                                "Карта не подходит. Ход переходит дальше."
                        );

                        new PassTurnCommand(game).execute();
                    }

                } else if (choice >= 0 && choice < cards.size()) {

                    Card selectedCard = cards.get(choice);

                    if (!GameRules.isLegalMove(selectedCard, state)) {
                        System.out.println("Эту карту нельзя выложить.");
                        continue;
                    }

                    CardColor chosenColor = chooseColor(selectedCard);

                    PlayCardCommand playCommand =
                            new PlayCardCommand(
                                    game,
                                    selectedCard,
                                    chosenColor
                            );

                    playCommand.execute();

                    handleUno(player);

                } else {

                    System.out.println("Неверный номер карты.");
                }

            } catch (IllegalArgumentException |
                     IllegalStateException exception) {

                System.out.println(exception.getMessage());
            }
        }

        System.out.println("\n========== ИГРА ОКОНЧЕНА ==========");

        String winnerName = game.getWinner().getName();
        int winnerScore = game.calculateWinnerScore();

        System.out.println("Победитель: " + winnerName);
        System.out.println("Очки победителя: " + winnerScore);

        try {
            statisticsSaveService.saveResult(
                    statisticsPath,
                    winnerName,
                    winnerScore
            );

            statistics.recordGame(winnerName, winnerScore);

            System.out.println("Статистика успешно сохранена!");

        } catch (IOException e) {
            System.out.println(
                    "Не удалось сохранить статистику: " + e.getMessage()
            );
        }

        System.out.println("\n========== СТАТИСТИКА ==========");
        System.out.println("Всего партий: " + statistics.getTotalGames());

        for (var entry : statistics.getWinsTable().entrySet()) {
            System.out.println(
                    entry.getKey() + " — побед: " + entry.getValue()
                            + ", очков: " + statistics.getTotalScore(entry.getKey())
            );
        }
    }

    private void handleUno(Player player) {
        if (game.getPendingUnoPlayer() == player) {
            System.out.println(
                    "\nУ вас осталась одна карта! Напишите UNO:"
            );

            String answer = scanner.nextLine();

            if (answer.equalsIgnoreCase("UNO")) {
                game.callUno(player);
                System.out.println("UNO объявлено!");
            } else {
                System.out.println("Вы не объявили UNO!");
            }
        }
    }

    private CardColor chooseColor(Card card) {
        if (!card.getValue().isWild()) {
            return null;
        }

        while (true) {
            System.out.println(
                    "Выберите цвет: RED, YELLOW, GREEN, BLUE"
            );

            String input = scanner.nextLine();

            try {
                return CardColor.valueOf(input.toUpperCase());
            } catch (IllegalArgumentException exception) {
                System.out.println("Такого цвета нет.");
            }
        }
    }
}
