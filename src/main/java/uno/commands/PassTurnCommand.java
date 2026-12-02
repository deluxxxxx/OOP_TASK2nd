package uno.commands;

import uno.model.Game;

/**
 * Команда передачи хода следующему игроку.
 * Реализует интерфейс Command.
 */
public class PassTurnCommand implements Command {

    private final Game game;

    /**
     * Создаёт команду передачи хода.
     *
     * @param game объект текущей игры
     */
    public PassTurnCommand(Game game) {
        if (game == null) {
            throw new IllegalArgumentException(
                    "Игра не может быть null"
            );
        }

        this.game = game;
    }

    /**
     * Выполняет передачу хода следующему игроку.
     */
    @Override
    public void execute() {
        game.passTurn();
    }
}
