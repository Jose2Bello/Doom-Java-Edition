package doom.view;

import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.math.Vec4;
import mandarina.render.TextureData;
import mandarina.render.Ui;
import mandarina.render.UiLayer;
import mandarina.render.Window;

import static doom.view.GameTheme.ACCENT;
import static doom.view.GameTheme.BLACK;
import static doom.view.GameTheme.HUD_LIGHT;

/**
 * Acabado arcade sobre el área 4:3: bandas, scanlines, viñeta y bisel.
 *
 * <p>Corre en la prioridad 991, después del HUD y los menús, y pinta en la capa
 * {@link UiLayer#OVERLAY}. Todo el efecto se dibuja con primitivas de UI; no
 * necesita shaders ni framebuffers extra.</p>
 */
@EngineModule(id = "crt-overlay", priority = 991, autoInstall = false)
public final class CrtOverlay implements FreeStep {

    private static final Vec4 SCANLINE = new Vec4(0f, 0f, 0f, 0.075f);
    private static final Vec4 GLASS_TINT = new Vec4(0.10f, 0.16f, 0.12f, 0.025f);
    private static final Vec4 BEZEL_EDGE = new Vec4(0.02f, 0.02f, 0.02f, 1f);
    private static final Vec4 GLASS = new Vec4(1f, 1f, 1f, 1f);

    private Ui ui;
    private Window window;
    private ArcadeViewport viewport;
    private TextureData vignette;

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "crt-overlay");
        window = services.require(Window.class, "crt-overlay");
        viewport = services.require(ArcadeViewport.class, "crt-overlay");
        vignette = Textures.vignette();
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (!viewport.ready() || window.width() <= 0 || window.height() <= 0) {
            return;
        }

        float left = viewport.frameX();
        float top = viewport.frameY();
        float width = viewport.frameWidth();
        float height = viewport.frameHeight();
        float right = left + width;
        float bottom = top + height;

        ui.layer(UiLayer.OVERLAY);
        drawBands(left, top, width, height, right, bottom);
        drawScanlines(left, top, width, height);
        var playArea = viewport.playArea();
        ui.image(vignette, playArea.x(), playArea.y(), playArea.width(),
                playArea.height(), GLASS);
        ui.rect(left, top, width, height, GLASS_TINT);
        drawBezel(left, top, width, height);
    }

    private void drawBands(float left, float top, float width, float height,
                           float right, float bottom) {
        fill(0f, 0f, left, window.height());
        fill(right, 0f, window.width() - right, window.height());
        fill(left, 0f, width, top);
        fill(left, bottom, width, window.height() - bottom);
    }

    private void drawScanlines(float left, float top, float width, float height) {
        float scale = viewport.scale();
        float spacing = Math.max(2f, 3f * scale);
        float thickness = Math.max(1f, scale);
        float limit = top + height;
        for (float y = top; y < limit; y += spacing) {
            float lineHeight = Math.min(thickness, limit - y);
            ui.rect(left, y, width, lineHeight, SCANLINE);
        }
    }

    private void drawBezel(float left, float top, float width, float height) {
        float scale = viewport.scale();
        float border = Math.max(4f, 6f * scale);
        float edge = Math.max(1f, scale);

        fill(left, top, width, border);
        fill(left, top + height - border, width, border);
        fill(left, top, border, height);
        fill(left + width - border, top, border, height);

        ui.rect(left + border, top, width - border * 2f, edge, BEZEL_EDGE);
        ui.rect(left, top + border, edge, height - border * 2f, BEZEL_EDGE);
        ui.rect(left + border, top + height - border - edge,
                width - border * 2f, edge, HUD_LIGHT);
        ui.rect(left + width - border - edge, top + border,
                edge, height - border * 2f, HUD_LIGHT);

        float accent = Math.max(1f, scale);
        ui.rect(left + border, top + border, width - border * 2f, accent, ACCENT);
        ui.rect(left + border, top + height - border - accent * 2f,
                width - border * 2f, accent, ACCENT);
        ui.rect(left + border, top + border, accent, height - border * 2f, ACCENT);
        ui.rect(left + width - border - accent * 2f, top + border,
                accent, height - border * 2f, ACCENT);
    }

    private void fill(float x, float y, float width, float height) {
        if (width > 0f && height > 0f) {
            ui.rect(x, y, width, height, BLACK);
        }
    }
}
