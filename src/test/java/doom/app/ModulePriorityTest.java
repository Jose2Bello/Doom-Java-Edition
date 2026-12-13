package doom.app;

import doom.view.ArcadeViewportModule;
import doom.view.CrtOverlay;
import doom.view.Hud;
import doom.view.HudLayout;
import doom.view.Menu;
import doom.view.MenuLayout;
import doom.view.ShotgunView;
import mandarina.core.EngineModule;
import mandarina.render.Renderer3D;
import mandarina.render.UiLayoutModule;
import mandarina.render.UiModule;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Bloquea el orden de los módulos del bucle para evitar que el layout se
 * construya después de los módulos que lo leen (crash al cambiar a GAME_OVER).
 */
class ModulePriorityTest {

    private static final List<Class<?>> ORDER = List.of(
            ArcadeViewportModule.class,
            Game.class,
            HudLayout.class,
            MenuLayout.class,
            UiLayoutModule.class,
            UiModule.class,
            ShotgunView.class,
            Hud.class,
            Menu.class,
            CrtOverlay.class,
            Renderer3D.class
    );

    @Test
    void prioritiesAreStrictlyIncreasingInExecutionOrder() {
        for (int i = 1; i < ORDER.size(); i++) {
            Class<?> previous = ORDER.get(i - 1);
            Class<?> current = ORDER.get(i);
            int previousPriority = priority(previous);
            int currentPriority = priority(current);

            assertTrue(previousPriority < currentPriority,
                    () -> previous.getSimpleName() + " (prioridad " + previousPriority
                            + ") debe ejecutarse antes que " + current.getSimpleName()
                            + " (prioridad " + currentPriority + ")");
        }
    }

    @Test
    void gameRunsBeforeLayouts() {
        int game = priority(Game.class);
        int hudLayout = priority(HudLayout.class);
        int menuLayout = priority(MenuLayout.class);

        assertTrue(game < hudLayout,
                () -> "Game (" + game + ") debe ejecutarse antes que HudLayout ("
                        + hudLayout + ")");
        assertTrue(game < menuLayout,
                () -> "Game (" + game + ") debe ejecutarse antes que MenuLayout ("
                        + menuLayout + ")");
    }

    private static int priority(Class<?> type) {
        EngineModule module = type.getAnnotation(EngineModule.class);
        assertNotNull(module, () -> type.getSimpleName() + " no declara @EngineModule");
        return module.priority();
    }
}
