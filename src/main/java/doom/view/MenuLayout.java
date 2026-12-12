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
 * módulo solo añade el panel del estado actual.</p>
 */
@EngineModule(id = "menu-layout", priority = 946, autoInstall = false)
public final class MenuLayout implements FreeStep {

    private static final int SCORE_ROWS = 10;

    private UiLayout layout;
    private GameSession session;

    @Override
    public void onStart(EngineServices services) {
        layout = services.require(UiLayout.class, "menu-layout");
        session = services.require(GameSession.class, "menu-layout");
    }

    @Override
    public void onFrame(FrameContext frame) {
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
        layout.panel("menu", Anchor.CENTER, 440, 420, UiInsets.all(24))
                .column("menu.column", 12)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(50), UiSize.fixed(360))
                .slot("menu.best", UiSize.fixed(24), UiSize.fixed(360))
                .slot("menu.start", UiSize.fixed(48), UiSize.fixed(320))
                .slot("menu.scores", UiSize.fixed(48), UiSize.fixed(320))
                .slot("menu.controls", UiSize.fixed(48), UiSize.fixed(320))
                .slot("menu.exit", UiSize.fixed(48), UiSize.fixed(320));
    }

    private void buildPause() {
        layout.panel("menu", Anchor.CENTER, 380, 300, UiInsets.all(24))
                .column("menu.column", 12)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(44), UiSize.fixed(300))
                .slot("menu.continue", UiSize.fixed(44), UiSize.fixed(300))
                .slot("menu.restart", UiSize.fixed(44), UiSize.fixed(300))
                .slot("menu.menu", UiSize.fixed(44), UiSize.fixed(300));
    }

    private void buildGameOver() {
        layout.panel("menu", Anchor.CENTER, 520, 500, UiInsets.all(24))
                .column("menu.column", 10)
                .align(UiAlign.CENTER)
                .slot("menu.title", UiSize.fixed(48), UiSize.fixed(440))
                .slot("menu.score", UiSize.fixed(28), UiSize.fixed(440))
                .slot("menu.wave", UiSize.fixed(24), UiSize.fixed(440))
                .slot("menu.initials", UiSize.fixed(80), UiSize.fixed(440))
                .slot("menu.hint", UiSize.fixed(22), UiSize.fixed(440))
                .slot("menu.save", UiSize.fixed(44), UiSize.fixed(320))
                .slot("menu.retry", UiSize.fixed(44), UiSize.fixed(320))
                .slot("menu.menu", UiSize.fixed(44), UiSize.fixed(320));
    }

    private void buildScores() {
        var column = layout.panel("menu", Anchor.CENTER, 640, 560, UiInsets.all(24))
                .column("menu.column", 8)
                .align(UiAlign.STRETCH)
                .slot("menu.title", 44);
        for (int i = 0; i < SCORE_ROWS; i++) {
            column.slot("menu.score" + i, 26);
        }
        column.slot("menu.retry", 44)
                .slot("menu.back", 44);
    }

    private void buildControls() {
        var column = layout.panel("menu", Anchor.CENTER, 640, 480, UiInsets.all(24))
                .column("menu.column", 8)
                .align(UiAlign.STRETCH)
                .slot("menu.title", 44);
        for (int i = 0; i < 8; i++) {
            column.slot("menu.line" + i, 24);
        }
        column.slot("menu.back", 44);
    }
}
