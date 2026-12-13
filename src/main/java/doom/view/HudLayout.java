package doom.view;

import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.render.Anchor;
import mandarina.render.UiInsets;
import mandarina.render.UiLayout;

/**
 * Define la posición del HUD antes de que el layout se calcule.
 *
 * <p>Corre en la prioridad 945. {@code UiLayoutModule} recalcula en 965 y
 * {@link Hud} dibuja en 989.</p>
 */
@EngineModule(id = "hud-layout", priority = 945, autoInstall = false)
public final class HudLayout implements FreeStep {

    private UiLayout layout;

    @Override
    public void onStart(EngineServices services) {
        layout = services.require(UiLayout.class, "hud-layout");
    }

    @Override
    public void onFrame(FrameContext frame) {
        layout.clear();
        layout.panel("hud", Anchor.BOTTOM_LEFT, 340, 180, UiInsets.all(12), 16, -16)
                .column("hud.column", 4)
                .slot("hud.title", 22)
                .slot("hud.health", 16)
                .slot("hud.healthText", 16)
                .slot("hud.ammo", 18)
                .slot("hud.score", 18)
                .slot("hud.wave", 18)
                .slot("hud.best", 18);
    }
}
