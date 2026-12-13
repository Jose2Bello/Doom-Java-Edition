package doom.view;

import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.render.Anchor;
import mandarina.render.UiInsets;
import mandarina.render.UiLayout;
import mandarina.render.UiSize;

/**
 * Define la barra de estado dentro del frame 4:3.
 *
 * <p>Corre en la prioridad 945. {@code UiLayoutModule} recalcula en 965 y
 * {@link Hud} dibuja en 989.</p>
 */
@EngineModule(id = "hud-layout", priority = 945, autoInstall = false)
public final class HudLayout implements FreeStep {

    private UiLayout layout;
    private ArcadeViewport viewport;

    @Override
    public void onStart(EngineServices services) {
        layout = services.require(UiLayout.class, "hud-layout");
        viewport = services.require(ArcadeViewport.class, "hud-layout");
    }

    @Override
    public void onFrame(FrameContext frame) {
        layout.clear();
        if (!viewport.ready()) {
            return;
        }

        float scale = viewport.scale();
        float barHeight = viewport.hudHeight();
        float bottomBand = viewport.frameY();
        layout.panel("hud", Anchor.BOTTOM_CENTER,
                        viewport.frameWidth(), barHeight,
                        UiInsets.of(8f * scale, 10f * scale, 8f * scale, 10f * scale),
                        0f, -bottomBand)
                .row("hud.row", 8f * scale)
                .slot("hud.ammo", UiSize.percent(0.24f))
                .slot("hud.health", UiSize.percent(0.22f))
                .slot("hud.score", UiSize.percent(0.30f))
                .slot("hud.wave", UiSize.percent(0.24f));
    }
}
