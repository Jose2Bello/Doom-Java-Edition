package doom.input;

import mandarina.input.InputMap;
import mandarina.input.Key;
import mandarina.input.MouseButton;

/** Define las acciones del juego en un único sitio. */
public final class GameControls {

    private GameControls() {
    }

    /** @return mapa de acciones del juego */
    public static InputMap inputMap() {
        return InputMap.builder()
                .bind("forward", Key.W, Key.UP)
                .bind("back", Key.S, Key.DOWN)
                .bind("left", Key.A, Key.LEFT)
                .bind("right", Key.D, Key.RIGHT)
                .bind("jump", Key.SPACE)
                .bind("pause", Key.ESCAPE)
                .bind("quit", Key.Q)
                .bind("shoot", Key.LEFT_CONTROL)
                .bindMouse("shoot", MouseButton.LEFT)
                .bind("reload", Key.R)
                .build();
    }
}
