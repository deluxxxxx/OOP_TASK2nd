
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

        Player player1 = new Player("Иван Сергеевич");
        Player player2 = new Player("Ульяшка");
        //Player player3 = new Player("Игрок 3");

        Deck deck = DeckFactory.createStandardDeck(new Random());

        DiscardPile discardPile = new DiscardPile();

        GameState state = new GameState(
                List.of(player1, player2),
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
