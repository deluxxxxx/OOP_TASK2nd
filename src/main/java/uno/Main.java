
package uno;

import uno.model.*;

import java.util.List;
import java.util.Random;
import java.util.Scanner;

/**
 * Главный класс приложения.
 * Создаёт необходимые объекты игры и запускает игровой процесс.
 */
public class Main {
    /**
     * Точка входа в приложение.
     * Создаёт игроков, колоду, стопку сброса и состояние игры,
     * после чего раздаёт карты и запускает игровой процесс.
     */
    public static void main(String[] args) {

        Player player1 = new Player("Игрок 1");
        Player player2 = new Player("Игрок 2");
        Player player3 = new Player("Игрок 3");

        long seed = args.length > 0
                ? Long.parseLong(args[0])
                : System.currentTimeMillis();

        Random random = new Random(seed);

        System.out.println("Seed партии: " + seed);

        Deck deck = DeckFactory.createStandardDeck(random);

        DiscardPile discardPile = new DiscardPile();

        GameState state = new GameState(
                List.of(player1, player2, player3),
                deck,
                discardPile
        );

        Game game = new Game(state);

        game.dealCards();

        Scanner scanner = new Scanner(System.in);

        GameRunner runner = new GameRunner(game, scanner);

        runner.start();
    }
}
