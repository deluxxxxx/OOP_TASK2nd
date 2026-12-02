package uno.commands;
/**
 * Определяет общий интерфейс для игровых команд.
 * Используется для единообразного выполнения различных действий.
 */
@FunctionalInterface
public interface Command {

    /**
     * Выполняет команду.
     */
    void execute();
}
