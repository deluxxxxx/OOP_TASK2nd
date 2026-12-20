
package uno.effects;

import uno.model.CardColor;

import java.util.Objects;
import java.util.Optional;

/**
 * Эффект смены цвета с возможностью оспаривания штрафа +4.
 */
public final class WildDrawFourEffect implements CardEffect {

    @Override
    public void apply(GameActions game, Optional<CardColor> chosenColor) {
        Objects.requireNonNull(game);
        Objects.requireNonNull(chosenColor);

        CardColor color = chosenColor.orElseThrow(
                () -> new IllegalArgumentException(
                        "Необходимо выбрать цвет"
                )
        );

        game.changeColor(color);
    }
}
