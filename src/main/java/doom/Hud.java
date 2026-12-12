package doom;

import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.ecs.World;
import mandarina.math.Vec4;
import mandarina.render.Anchor;
import mandarina.render.Ui;
import mandarina.render.UiLayer;
import mandarina.render.UiLayout;
import mandarina.render.UiRect;
import mandarina.render.UiStyle;

/**
 * HUD del juego: vida, enemigos vivos y mira central.
 */
@EngineModule(id = "hud", priority = 990, autoInstall = false)
public final class Hud implements FreeStep {

    private static final Vec4 ACCENT = new Vec4(1.0f, 0.72f, 0.30f, 1f);
    private static final Vec4 TEXT = new Vec4(0.92f, 0.95f, 0.99f, 1f);
    private static final Vec4 DANGER = new Vec4(0.95f, 0.25f, 0.20f, 1f);

    private final UiStyle style = UiStyle.defaults();

    private Ui ui;
    private UiLayout layout;
    private Jugador jugador;
    private World world;

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "hud");
        layout = services.require(UiLayout.class, "hud");
        jugador = services.require(Jugador.class, "hud");
        world = services.require(World.class, "hud");
    }

    @Override
    public void onFrame(FrameContext frame) {
        ui.layer(UiLayer.HUD);

        UiRect panel = layout.rect("hud");
        ui.panel(panel, style);
        ui.rect(panel.x(), panel.y(), 4, panel.height(), ACCENT);

        float vida = jugador.vida();
        Vec4 colorVida = vida < 30f ? DANGER : TEXT;

        UiRect titulo = layout.rect("hud.titulo");
        ui.text("VIDA " + (int) vida, titulo.x(), titulo.y(), 2.0f, colorVida);

        UiRect barra = layout.rect("hud.vida");
        ui.progressBar(barra, vida, 0f, jugador.vidaMax());

        UiRect linea = layout.rect("hud.linea");
        int enemigos = world.query(Enemigo.class).size();
        ui.text("ENEMIGOS " + enemigos, linea.x(), linea.y(), 1.5f, TEXT);

        ui.rect(Anchor.CENTER, -1, -10, 2, 20, TEXT);
        ui.rect(Anchor.CENTER, -10, -1, 20, 2, TEXT);

        ui.layer(UiLayer.DEFAULT);
    }
}
