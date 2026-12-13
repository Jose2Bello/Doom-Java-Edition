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
import mandarina.render.Ui;
import mandarina.render.UiLayer;
import mandarina.render.UiLayout;
import mandarina.render.UiRect;

import java.util.Locale;

import static doom.view.GameTheme.ACCENT;
import static doom.view.GameTheme.BLACK;
import static doom.view.GameTheme.DANGER;
import static doom.view.GameTheme.DAMAGE;
import static doom.view.GameTheme.HUD_AMBER;
import static doom.view.GameTheme.HUD_BG;
import static doom.view.GameTheme.HUD_DARK;
import static doom.view.GameTheme.HUD_INNER;
import static doom.view.GameTheme.HUD_LABEL;
import static doom.view.GameTheme.HUD_LIGHT;
import static doom.view.GameTheme.HUD_PANEL;
import static doom.view.GameTheme.HUD_VALUE;
import static doom.view.GameTheme.MUTED;
import static doom.view.GameTheme.TEXT;

/** Barra de estado clásica de Doom: munición, vida, puntos y oleada. */
@EngineModule(id = "hud", priority = 989, autoInstall = false)
public final class Hud implements FreeStep {

    private static final Vec4 SCAN_ACCENT = new Vec4(ACCENT.x(), ACCENT.y(), ACCENT.z(), 0.62f);
    private static final Vec4 BANNER_BG = new Vec4(0f, 0f, 0f, 0.56f);

    private Ui ui;
    private UiLayout layout;
    private GameSession session;
    private Player player;
    private Weapon weapon;
    private World world;
    private HighScoreTable highScores;
    private ArcadeViewport viewport;

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "hud");
        layout = services.require(UiLayout.class, "hud");
        session = services.require(GameSession.class, "hud");
        player = services.require(Player.class, "hud");
        weapon = services.require(Weapon.class, "hud");
        world = services.require(World.class, "hud");
        highScores = services.require(HighScoreTable.class, "hud");
        viewport = services.require(ArcadeViewport.class, "hud");
    }

    @Override
    public void onFrame(FrameContext frame) {
        GameState state = session.state();
        if (state != GameState.PLAYING && state != GameState.PAUSED) {
            return;
        }
        if (!viewport.ready()) {
            return;
        }

        ui.layer(UiLayer.HUD);
        UiRect panel = layout.rect("hud");
        drawHudFrame(panel);

        float scale = viewport.scale();
        drawAmmo(layout.rect("hud.ammo"), scale, frame);
        drawHealth(layout.rect("hud.health"), scale, frame);
        drawScore(layout.rect("hud.score"), scale);
        drawWave(layout.rect("hud.wave"), scale);

        drawWaveBanner();
        drawCrosshair();
        drawDamageFlash();
        ui.layer(UiLayer.DEFAULT);
    }

    private void drawHudFrame(UiRect panel) {
        float scale = viewport.scale();
        ui.rect(panel, HUD_BG);
        ui.rect(panel.x(), panel.y(), panel.width(), Math.max(1f, 2f * scale), HUD_LIGHT);
        ui.rect(panel.x(), panel.y() + 2f * scale, panel.width(),
                Math.max(1f, scale), SCAN_ACCENT);
        ui.rect(panel.x(), panel.bottom() - Math.max(2f, 3f * scale), panel.width(),
                Math.max(2f, 3f * scale), BLACK);
    }

    private void drawAmmo(UiRect rect, float scale, FrameContext frame) {
        int total = weapon.ammo() + weapon.reserve();
        String sub;
        Vec4 subColor;
        if (weapon.reloading()) {
            sub = "RECARGANDO " + Math.round(weapon.reloadProgress() * 100f) + "%";
            subColor = HUD_AMBER;
        } else if (weapon.ammo() == 0 && weapon.reserve() == 0) {
            sub = "CLIC: CULATAZO";
            subColor = DANGER;
        } else if (total <= 8) {
            sub = "MUNICION BAJA";
            subColor = DANGER;
        } else {
            sub = "RESERVA " + weapon.reserve() + "/" + weapon.maxReserve();
            subColor = HUD_LABEL;
        }
        boolean alert = total <= 8 && !weapon.reloading();
        drawCell(rect, scale, "MUNICION",
                String.format(Locale.ROOT, "%02d", weapon.ammo()),
                sub, subColor, alert && flash(frame));
    }

    private void drawHealth(UiRect rect, float scale, FrameContext frame) {
        float health = player.health();
        String status;
        Vec4 statusColor;
        if (health >= 70f) {
            status = "ESTABLE";
            statusColor = MUTED;
        } else if (health >= 35f) {
            status = "HERIDO";
            statusColor = HUD_AMBER;
        } else {
            status = "CRITICO";
            statusColor = DANGER;
        }
        drawCell(rect, scale, "VIDA",
                String.format(Locale.ROOT, "%03d", (int) health),
                status, statusColor, health < 30f && flash(frame));
    }

    private void drawScore(UiRect rect, float scale) {
        int record = Math.max(highScores.bestScore(), session.score());
        drawCell(rect, scale, "PUNTOS",
                String.format(Locale.ROOT, "%06d", session.score()),
                String.format(Locale.ROOT, "RECORD %06d", record),
                HUD_LABEL, false);
    }

    private void drawWave(UiRect rect, float scale) {
        drawCell(rect, scale, "OLEADA",
                String.format(Locale.ROOT, "%02d", session.wave()),
                String.format(Locale.ROOT, "ENEMIGOS %02d", world.query(Enemy.class).size()),
                HUD_LABEL, false);
    }

    private boolean flash(FrameContext frame) {
        return ((int) (frame.elapsedSeconds() * 4f) & 1) == 0;
    }

    private void drawCell(UiRect rect, float scale, String label, String value,
                          String sub, Vec4 subColor, boolean flash) {
        float border = Math.max(1f, 2f * scale);
        ui.rect(rect, HUD_PANEL);
        ui.rect(rect.x(), rect.y(), rect.width(), border, HUD_LIGHT);
        ui.rect(rect.x(), rect.y(), border, rect.height(), HUD_LIGHT);
        ui.rect(rect.x(), rect.bottom() - border, rect.width(), border, HUD_DARK);
        ui.rect(rect.right() - border, rect.y(), border, rect.height(), HUD_DARK);

        UiRect inner = rect.inset(Math.max(3f, 4f * scale));
        ui.rect(inner, HUD_INNER);
        drawRivets(rect, scale);

        UiRect labelRect = new UiRect(inner.x(), inner.y() + 2f * scale,
                inner.width(), Math.max(12f, 20f * scale));
        ui.textCentered(label, labelRect, Math.max(1f, 2f * scale), HUD_LABEL);

        Vec4 valueColor = flash ? DANGER : HUD_VALUE;
        UiRect valueRect = new UiRect(inner.x(), inner.y() + inner.height() * 0.26f,
                inner.width(), inner.height() * 0.48f);
        textCenteredShadow(value, valueRect, Math.max(2f, 5f * scale),
                valueColor, Math.max(1f, 2f * scale));

        UiRect subRect = new UiRect(inner.x(), inner.bottom() - Math.max(14f, 22f * scale),
                inner.width(), Math.max(12f, 18f * scale));
        ui.textCentered(sub, subRect, Math.max(0.9f, 1.6f * scale), subColor);
    }

    private void drawRivets(UiRect rect, float scale) {
        float size = Math.max(2f, 3f * scale);
        float inset = Math.max(4f, 6f * scale);
        Vec4 color = new Vec4(0.40f, 0.37f, 0.32f, 1f);
        ui.rect(rect.x() + inset, rect.y() + inset, size, size, color);
        ui.rect(rect.right() - inset - size, rect.y() + inset, size, size, color);
        ui.rect(rect.x() + inset, rect.bottom() - inset - size, size, size, color);
        ui.rect(rect.right() - inset - size, rect.bottom() - inset - size, size, size, color);
    }

    private void textCenteredShadow(String text, UiRect rect, float scale, Vec4 color, float shadow) {
        ui.textCentered(text, rect.translate(shadow, shadow), scale, BLACK);
        ui.textCentered(text, rect, scale, color);
    }

    private void drawWaveBanner() {
        if (session.state() != GameState.PLAYING || session.waveBanner() <= 0f) {
            return;
        }
        float scale = viewport.scale();
        float width = Math.min(viewport.frameWidth() * 0.72f, 620f * scale);
        float height = 64f * scale;
        UiRect banner = new UiRect(
                viewport.frameX() + (viewport.frameWidth() - width) * 0.5f,
                viewport.frameY() + viewport.frameHeight() * 0.16f,
                width, height);
        ui.rect(banner, BANNER_BG);
        ui.rect(banner.x(), banner.y(), banner.width(), Math.max(1f, scale), SCAN_ACCENT);
        ui.rect(banner.x(), banner.bottom() - Math.max(1f, scale),
                banner.width(), Math.max(1f, scale), SCAN_ACCENT);
        textCenteredShadow(String.format(Locale.ROOT, "OLEADA %02d", session.wave()),
                banner, Math.max(2f, 3.8f * scale), ACCENT, Math.max(1f, 2f * scale));
    }

    private void drawCrosshair() {
        float scale = viewport.scale();
        float centerX = viewport.frameX() + viewport.frameWidth() * 0.5f;
        float centerY = viewport.frameY() + viewport.frameHeight() * 0.5f;
        float size = (session.hitMarker() > 0f ? 22f : 18f) * scale;
        float gap = 4f * scale;
        float thickness = Math.max(1f, 2f * scale);
        Vec4 color = session.hitMarker() > 0f ? ACCENT : TEXT;

        crosshair(centerX, centerY, size, gap, thickness, BLACK);
        crosshair(centerX, centerY, Math.max(2f, size - 2f * scale),
                gap + scale, thickness, color);
        ui.rect(centerX - thickness * 0.5f, centerY - thickness * 0.5f,
                thickness, thickness, color);
    }

    private void crosshair(float centerX, float centerY, float size, float gap,
                           float thickness, Vec4 color) {
        ui.rect(centerX - thickness * 0.5f, centerY - gap - size, thickness, size, color);
        ui.rect(centerX - thickness * 0.5f, centerY + gap, thickness, size, color);
        ui.rect(centerX - gap - size, centerY - thickness * 0.5f, size, thickness, color);
        ui.rect(centerX + gap, centerY - thickness * 0.5f, size, thickness, color);
    }

    private void drawDamageFlash() {
        if (session.state() != GameState.PLAYING || session.damageFlash() <= 0f) {
            return;
        }
        float alpha = Math.min(0.30f, session.damageFlash() * 0.8f);
        UiRect area = viewport.playArea();
        ui.layer(UiLayer.OVERLAY);
        ui.rect(area, new Vec4(DAMAGE.x(), DAMAGE.y(), DAMAGE.z(), alpha));
    }
}
