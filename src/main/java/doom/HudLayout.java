package doom;

import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.render.Anchor;
import mandarina.render.UiInsets;
import mandarina.render.UiLayout;

/**
 * Define la posicion del HUD antes de que el layout se calcule.
 *
 * <p>Corre en la prioridad 945; {@code UiLayoutModule} recalcula en 965 y
 * {@link Hud} dibuja en 990.</p>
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
        layout.panel("hud", Anchor.BOTTOM_LEFT, 300, 96, UiInsets.all(12), 16, -16)
                .column("hud.columna", 6)
                .slot("hud.titulo", 22)
                .slot("hud.vida", 18)
                .slot("hud.linea", 18);
    }
}
