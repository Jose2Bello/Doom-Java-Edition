package doom.view;

import doom.app.GameSession;
import doom.app.GameState;
import doom.model.Enemy;
import doom.model.Player;
import doom.model.Weapon;
import doom.score.HighScoreTable;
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
import mandarina.render.Window;

import java.util.Locale;

/** HUD de la partida: vida, puntuación, oleada, enemigos, mira y avisos. */
@EngineModule(id = "hud", priority = 989, autoInstall = false)
public final class Hud implements FreeStep {

    private static final Vec4 ACCENT = new Vec4(1.0f, 0.72f, 0.30f, 1f);
    private static final Vec4 TEXT = new Vec4(0.92f, 0.95f, 0.99f, 1f);
    private static final Vec4 MUTED = new Vec4(0.62f, 0.68f, 0.78f, 1f);
    private static final Vec4 DANGER = new Vec4(0.95f, 0.25f, 0.20f, 1f);
    private static final Vec4 DAMAGE = new Vec4(0.8f, 0.04f, 0.04f, 1f);

    private final UiStyle style = UiStyle.defaults();

    private Ui ui;
    private UiLayout layout;
    private GameSession session;
    private Player player;
    private Weapon weapon;
    private World world;
    private HighScoreTable highScores;
    private Window window;

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "hud");
        layout = services.require(UiLayout.class, "hud");
        session = services.require(GameSession.class, "hud");
        player = services.require(Player.class, "hud");
        weapon = services.require(Weapon.class, "hud");
        world = services.require(World.class, "hud");
        highScores = services.require(HighScoreTable.class, "hud");
        window = services.require(Window.class, "hud");
    }

    @Override
    public void onFrame(FrameContext frame) {
        GameState state = session.state();
        if (state != GameState.PLAYING && state != GameState.PAUSED) {
            return;
        }

        ui.layer(UiLayer.HUD);
        UiRect panel = layout.rect("hud");
        ui.panel(panel, style);
        ui.rect(panel.x(), panel.y(), 4, panel.height(), ACCENT);

        UiRect title = layout.rect("hud.title");
        UiRect health = layout.rect("hud.health");
        UiRect healthText = layout.rect("hud.healthText");
        UiRect ammo = layout.rect("hud.ammo");
        UiRect score = layout.rect("hud.score");
        UiRect wave = layout.rect("hud.wave");
        UiRect best = layout.rect("hud.best");

        ui.text("DOOM JAVA", title.x(), title.y(), 1.8f, ACCENT);
        ui.progressBar(health, player.health(), 0f, player.maxHealth());

        Vec4 healthColor = player.health() < 30f ? DANGER : TEXT;
        ui.text(String.format(Locale.ROOT, "VIDA %03d", (int) player.health()),
                healthText.x(), healthText.y(), 1.4f, healthColor);

        String municion = weapon.reloading()
                ? "RECARGANDO " + Math.round(weapon.reloadProgress() * 100) + "%"
                : "MUNICION " + weapon.ammo() + "/" + weapon.capacity()
                        + "   RESERVA " + weapon.reserve();
        Vec4 ammoColor = !weapon.reloading() && weapon.ammo() == 0 && weapon.reserve() == 0
                ? DANGER : TEXT;
        ui.text(municion, ammo.x(), ammo.y(), 1.3f, ammoColor);

        ui.text(String.format(Locale.ROOT, "SCORE %06d", session.score()),
                score.x(), score.y(), 1.6f, TEXT);
        ui.text(String.format(Locale.ROOT, "OLEADA %02d   ENEMIGOS %02d",
                        session.wave(), world.query(Enemy.class).size()),
                wave.x(), wave.y(), 1.5f, MUTED);
        int record = Math.max(highScores.bestScore(), session.score());
        ui.text(String.format(Locale.ROOT, "RECORD %06d", record),
                best.x(), best.y(), 1.4f, MUTED);

        drawCrosshair();
        drawWaveBanner();
        drawDamageFlash();
        ui.layer(UiLayer.DEFAULT);
    }

    private void drawCrosshair() {
        Vec4 color = session.hitMarker() > 0 ? ACCENT : TEXT;
        float size = session.hitMarker() > 0 ? 24 : 20;
        ui.rect(Anchor.CENTER, -1, -size / 2, 2, size, color);
        ui.rect(Anchor.CENTER, -size / 2, -1, size, 2, color);
    }

    private void drawWaveBanner() {
        if (session.state() == GameState.PLAYING && session.waveBanner() > 0) {
            ui.text("OLEADA " + session.wave(), Anchor.TOP_CENTER, 0, 80, 3f, ACCENT);
        }
    }

    private void drawDamageFlash() {
        if (session.state() != GameState.PLAYING || session.damageFlash() <= 0) {
            return;
        }
        float alpha = Math.min(0.28f, session.damageFlash() * 0.8f);
        ui.layer(UiLayer.OVERLAY);
        ui.rect(0, 0, window.width(), window.height(),
                new Vec4(DAMAGE.x(), DAMAGE.y(), DAMAGE.z(), alpha));
    }
}
