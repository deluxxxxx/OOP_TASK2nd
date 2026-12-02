
package uno.commands;

import uno.model.Card;
import uno.model.Game;

/**
 * Команда взятия карты из колоды.
 * Реализует интерфейс Command.
 */
public class DrawCardCommand implements Command {

    private final Game game;
    private Card drawnCard;

    /**
     * Создаёт команду взятия карты.
     *
     * @param game объект текущей игры
     */
    public DrawCardCommand(Game game) {
        if (game == null) {
            throw new IllegalArgumentException("Игра не может быть null");
        }
        this.game = game;
    }

    /**
     * Выполняет взятие карты текущим игроком.
     */
    @Override
    public void execute() {
        drawnCard = game.drawCard();
    }

    /**
     * Возвращает карту, полученную при выполнении команды.
     *
     * @return взятая карта
     */
    public Card getDrawnCard() {
        return drawnCard;
    }
}
