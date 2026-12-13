package doom.view;

import doom.app.GameSession;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.render.Anchor;
import mandarina.render.UiAlign;
import mandarina.render.UiInsets;
import mandarina.render.UiLayout;
import mandarina.render.UiSize;

/**
 * Define los paneles de menú según el estado del juego.
 *
 * <p>Corre justo después de {@link HudLayout}; el HUD limpia el árbol y este
 * módulo solo añade el panel del estado actual. Los tamaños se escalan con el
 * frame 4:3 para que los menús sigan siendo legibles al redimensionar.</p>
 */
@EngineModule(id = "menu-layout", priority = 946, autoInstall = false)
public final class MenuLayout implements FreeStep {

    private static final int SCORE_ROWS = 10;

    private UiLayout layout;
    private GameSession session;
    private ArcadeViewport viewport;

    @Override
    public void onStart(EngineServices services) {
        layout = services.require(UiLayout.class, "menu-layout");
        session = services.require(GameSession.class, "menu-layout");
        viewport = services.require(ArcadeViewport.class, "menu-layout");
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (!viewport.ready()) {
            return;
        }
        switch (session.state()) {
            case MENU -> buildMenu();
            case PAUSED -> buildPause();
            case GAME_OVER -> buildGameOver();
            case SCORES -> buildScores();
            case CONTROLS -> buildControls();
            case PLAYING -> {
                // Sin panel: el HUD ya está construido.
            }
        }
    }

    private void buildMenu() {
        float s = viewport.scale();
        layout.panel("menu", Anchor.CENTER, 560f * s, 460f * s, UiInsets.all(28f * s))
                .column("menu.column", 12f * s)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(58f * s), UiSize.fixed(440f * s))
                .slot("menu.best", UiSize.fixed(24f * s), UiSize.fixed(440f * s))
                .slot("menu.start", UiSize.fixed(52f * s), UiSize.fixed(380f * s))
                .slot("menu.scores", UiSize.fixed(52f * s), UiSize.fixed(380f * s))
                .slot("menu.controls", UiSize.fixed(52f * s), UiSize.fixed(380f * s))
                .slot("menu.exit", UiSize.fixed(52f * s), UiSize.fixed(380f * s));
    }

    private void buildPause() {
        float s = viewport.scale();
        layout.panel("menu", Anchor.CENTER, 460f * s, 360f * s, UiInsets.all(28f * s))
                .column("menu.column", 12f * s)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(54f * s), UiSize.fixed(360f * s))
                .slot("menu.continue", UiSize.fixed(52f * s), UiSize.fixed(340f * s))
                .slot("menu.restart", UiSize.fixed(52f * s), UiSize.fixed(340f * s))
                .slot("menu.menu", UiSize.fixed(52f * s), UiSize.fixed(340f * s));
    }

    private void buildGameOver() {
        float s = viewport.scale();
        layout.panel("menu", Anchor.CENTER, 640f * s, 580f * s, UiInsets.all(28f * s))
                .column("menu.column", 10f * s)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(56f * s), UiSize.fixed(520f * s))
                .slot("menu.score", UiSize.fixed(32f * s), UiSize.fixed(520f * s))
                .slot("menu.wave", UiSize.fixed(26f * s), UiSize.fixed(520f * s))
                .slot("menu.initials", UiSize.fixed(90f * s), UiSize.fixed(520f * s))
                .slot("menu.hint", UiSize.fixed(24f * s), UiSize.fixed(520f * s))
                .slot("menu.save", UiSize.fixed(50f * s), UiSize.fixed(360f * s))
                .slot("menu.retry", UiSize.fixed(50f * s), UiSize.fixed(360f * s))
                .slot("menu.menu", UiSize.fixed(50f * s), UiSize.fixed(360f * s));
    }

    private void buildScores() {
        float s = viewport.scale();
        var column = layout.panel("menu", Anchor.CENTER, 820f * s, 620f * s,
                        UiInsets.all(28f * s))
                .column("menu.column", 8f * s)
                .align(UiAlign.STRETCH)
                .slot("menu.title", 48f * s);
        for (int i = 0; i < SCORE_ROWS; i++) {
            column.slot("menu.score" + i, 28f * s);
        }
        column.slot("menu.retry", 48f * s)
                .slot("menu.back", 48f * s);
    }

    private void buildControls() {
        float s = viewport.scale();
        var column = layout.panel("menu", Anchor.CENTER, 760f * s, 560f * s,
                        UiInsets.all(28f * s))
                .column("menu.column", 8f * s)
                .align(UiAlign.STRETCH)
                .slot("menu.title", 48f * s);
        for (int i = 0; i < 8; i++) {
            column.slot("menu.line" + i, 26f * s);
        }
        column.slot("menu.back", 48f * s);
    }
}
