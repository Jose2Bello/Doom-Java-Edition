package doom.view;

import doom.app.Game;
import doom.app.GameSession;
import doom.app.GameState;
import doom.score.HighScoreTable;
import doom.score.ScoreEntry;
import mandarina.core.EngineLog;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.input.Input;
import mandarina.input.Key;
import mandarina.math.Vec4;
import mandarina.render.Ui;
import mandarina.render.UiId;
import mandarina.render.UiInteraction;
import mandarina.render.UiLayer;
import mandarina.render.UiLayout;
import mandarina.render.UiRect;
import mandarina.render.UiStyle;
import mandarina.render.Window;

import java.util.List;
import java.util.Locale;

import static doom.view.GameTheme.ACCENT;
import static doom.view.GameTheme.BLACK;
import static doom.view.GameTheme.GOLD;
import static doom.view.GameTheme.MUTED;
import static doom.view.GameTheme.TEXT;

/** Menús de inicio, pausa, game over, puntuaciones y controles. */
@EngineModule(id = "menu", priority = 990, autoInstall = false)
public final class Menu implements FreeStep {

    private static final UiId START = UiId.of("menu.start");
    private static final UiId SCORES = UiId.of("menu.scores");
    private static final UiId CONTROLS = UiId.of("menu.controls");
    private static final UiId EXIT = UiId.of("menu.exit");
    private static final UiId CONTINUE = UiId.of("menu.continue");
    private static final UiId RESTART = UiId.of("menu.restart");
    private static final UiId MAIN_MENU = UiId.of("menu.menu");
    private static final UiId SAVE = UiId.of("menu.save");
    private static final UiId RETRY = UiId.of("menu.retry");
    private static final UiId BACK = UiId.of("menu.back");
    private static final UiId[] INITIAL_IDS = {
            UiId.of("menu.init0"), UiId.of("menu.init1"), UiId.of("menu.init2")
    };

    private static final Vec4 SHADE = new Vec4(0f, 0f, 0f, 0.66f);
    private static final Vec4 GOLD_LINE = new Vec4(GOLD.x(), GOLD.y(), GOLD.z(), 0.55f);

    private Ui ui;
    private UiLayout layout;
    private GameSession session;
    private Game game;
    private HighScoreTable highScores;
    private Input input;
    private Window window;
    private ArcadeViewport viewport;
    private UiStyle style = UiStyle.defaults();
    private GameState lastState;
    private GameState warnedState;

    @Override
    public void onStart(EngineServices services) {
        ui = services.require(Ui.class, "menu");
        layout = services.require(UiLayout.class, "menu");
        session = services.require(GameSession.class, "menu");
        game = services.require(Game.class, "menu");
        highScores = services.require(HighScoreTable.class, "menu");
        input = services.require(Input.class, "menu");
        window = services.require(Window.class, "menu");
        viewport = services.require(ArcadeViewport.class, "menu");
    }

    @Override
    public void onFrame(FrameContext frame) {
        if (session.state() != lastState) {
            ui.clearFocus();
            lastState = session.state();
        }

        // El layout del estado actual se construye antes de este modulo; si por
        // un cambio de estado en el mismo frame todavia no existe, se espera al
        // siguiente en lugar de fallar.
        if (session.state() != GameState.PLAYING && layout.find("menu").isEmpty()) {
            if (warnedState != session.state()) {
                EngineLog.error("menu", "layout no disponible para el estado "
                        + session.state());
                warnedState = session.state();
            }
            return;
        }
        warnedState = null;
        style = GameTheme.uiStyle(scale());

        switch (session.state()) {
            case MENU -> drawMainMenu();
            case PAUSED -> drawPause();
            case GAME_OVER -> drawGameOver();
            case SCORES -> drawScores();
            case CONTROLS -> drawControls();
            case PLAYING -> {
                // Sin menú.
            }
        }
    }

    private float scale() {
        return viewport.ready() ? viewport.scale() : 1f;
    }

    private void beginPanel() {
        float s = scale();
        ui.layer(UiLayer.MENU);
        ui.modal(true);
        ui.rect(0, 0, window.width(), window.height(), SHADE);
        UiRect panel = layout.rect("menu");
        ui.panel(panel, style);
        ui.rect(panel.x(), panel.y(), panel.width(), Math.max(2f, 4f * s), ACCENT);
        ui.rect(panel.x(), panel.y() + Math.max(2f, 4f * s), panel.width(),
                Math.max(1f, s), GOLD_LINE);
    }

    private void endPanel() {
        ui.layer(UiLayer.DEFAULT);
    }

    private void drawMainMenu() {
        beginPanel();
        title("DOOM JAVA EDITION", "menu.title", 2.8f, ACCENT);
        textCentered("RECORD " + String.format(Locale.ROOT, "%06d",
                highScores.bestScore()), "menu.best", 1.5f, MUTED);

        boolean start = ui.button(START, layout.rect("menu.start"), "JUGAR", style, true);
        marker(START, layout.rect("menu.start"));
        boolean scores = ui.button(SCORES, layout.rect("menu.scores"),
                "PUNTUACIONES", style, true);
        marker(SCORES, layout.rect("menu.scores"));
        boolean controls = ui.button(CONTROLS, layout.rect("menu.controls"),
                "CONTROLES", style, true);
        marker(CONTROLS, layout.rect("menu.controls"));
        boolean exit = ui.button(EXIT, layout.rect("menu.exit"), "SALIR", style, true);
        marker(EXIT, layout.rect("menu.exit"));

        if (start) {
            game.startNewRun();
        } else if (scores) {
            game.showScores();
        } else if (controls) {
            game.showControls();
        } else if (exit) {
            game.quit();
        }
        endPanel();
    }

    private void drawPause() {
        beginPanel();
        title("PAUSA", "menu.title", 3.0f, ACCENT);

        boolean resume = ui.button(CONTINUE, layout.rect("menu.continue"),
                "CONTINUAR", style, true);
        marker(CONTINUE, layout.rect("menu.continue"));
        boolean restart = ui.button(RESTART, layout.rect("menu.restart"),
                "REINICIAR", style, true);
        marker(RESTART, layout.rect("menu.restart"));
        boolean menu = ui.button(MAIN_MENU, layout.rect("menu.menu"),
                "MENU", style, true);
        marker(MAIN_MENU, layout.rect("menu.menu"));

        if (resume) {
            game.resume();
        } else if (restart) {
            game.restartRun();
        } else if (menu) {
            game.returnToMenu();
        }
        endPanel();
    }

    private void drawGameOver() {
        boolean saveKey = input.wasKeyPressed(Key.ENTER);
        if (saveKey) {
            ui.clearFocus();
        }
        if (input.wasKeyPressed(Key.UP)) {
            session.cycleInitial(1);
        }
        if (input.wasKeyPressed(Key.DOWN)) {
            session.cycleInitial(-1);
        }
        if (input.wasKeyPressed(Key.LEFT)) {
            session.moveInitialSlot(-1);
        }
        if (input.wasKeyPressed(Key.RIGHT)) {
            session.moveInitialSlot(1);
        }

        beginPanel();
        title("GAME OVER", "menu.title", 3.0f, ACCENT);
        textCentered(String.format(Locale.ROOT, "PUNTOS %06d", session.score()),
                "menu.score", 2.1f, TEXT);
        textCentered(String.format(Locale.ROOT, "OLEADA %02d   BAJAS %02d",
                session.wave(), session.kills()), "menu.wave", 1.6f, MUTED);
        drawInitials();
        textCentered("FLECHAS CAMBIAN INICIALES - ENTER GUARDA",
                "menu.hint", 1.2f, MUTED);

        boolean save = ui.button(SAVE, layout.rect("menu.save"), "GUARDAR", style, true);
        marker(SAVE, layout.rect("menu.save"));
        boolean retry = ui.button(RETRY, layout.rect("menu.retry"),
                "REINTENTAR", style, true);
        marker(RETRY, layout.rect("menu.retry"));
        boolean menu = ui.button(MAIN_MENU, layout.rect("menu.menu"),
                "MENU", style, true);
        marker(MAIN_MENU, layout.rect("menu.menu"));

        if (save || saveKey) {
            game.saveScore();
        } else if (retry) {
            game.restartRun();
        } else if (menu) {
            game.returnToMenu();
        }
        endPanel();
    }

    private void drawInitials() {
        float s = scale();
        UiRect area = layout.rect("menu.initials");
        float boxWidth = 64f * s;
        float boxHeight = 76f * s;
        float gap = 12f * s;
        float total = boxWidth * 3 + gap * 2;
        float x = area.x() + (area.width() - total) * 0.5f;
        float y = area.y() + (area.height() - boxHeight) * 0.5f;

        for (int i = 0; i < 3; i++) {
            UiRect box = new UiRect(x + i * (boxWidth + gap), y, boxWidth, boxHeight);
            boolean selected = i == session.initialSlot();
            ui.rect(box, selected ? style.backgroundPressed() : style.background());
            ui.border(box, selected ? ACCENT : style.border(), Math.max(1f, 2f * s));
            ui.textCentered(String.valueOf(session.initials().charAt(i)), box,
                    Math.max(2f, 3.6f * s), selected ? ACCENT : TEXT);
            UiInteraction hit = ui.interact(INITIAL_IDS[i], box);
            if (hit.clicked()) {
                session.initialSlot(i);
            }
        }
    }

    private void drawScores() {
        beginPanel();
        title("PUNTUACIONES", "menu.title", 2.6f, ACCENT);

        List<ScoreEntry> entries = highScores.entries();
        float s = scale();
        for (int i = 0; i < 10; i++) {
            UiRect row = layout.rect("menu.score" + i);
            if (i < entries.size()) {
                ScoreEntry entry = entries.get(i);
                String line = String.format(Locale.ROOT, "%02d  %s  %06d  OLEADA %02d  %s",
                        i + 1, entry.initials(), entry.score(), entry.wave(),
                        entry.formattedDate());
                ui.text(line, row.x(), row.y() + 6f * s,
                        Math.max(1f, 1.35f * s), i == 0 ? ACCENT : TEXT);
            } else if (i == 0) {
                ui.textCentered("SIN PUNTUACIONES", row,
                        Math.max(1f, 1.6f * s), MUTED);
            }
        }

        boolean retry = ui.button(RETRY, layout.rect("menu.retry"),
                "REINTENTAR", style, true);
        marker(RETRY, layout.rect("menu.retry"));
        boolean back = ui.button(BACK, layout.rect("menu.back"), "VOLVER", style, true);
        marker(BACK, layout.rect("menu.back"));

        if (retry) {
            game.restartRun();
        } else if (back) {
            game.returnToMenu();
        }
        endPanel();
    }

    private void drawControls() {
        beginPanel();
        title("CONTROLES", "menu.title", 2.6f, ACCENT);

        String[] lines = {
                "WASD O FLECHAS - MOVER",
                "RATON - MIRAR",
                "CLIC IZQUIERDO O CTRL - DISPARAR",
                "ESC - PAUSA",
                "TAB - NAVEGAR MENUS",
                "ENTER - CONFIRMAR",
                "FLECHAS - INICIALES EN GAME OVER",
                "SOBREVIVE A LAS OLEADAS Y HAZ PUNTOS"
        };
        float s = scale();
        for (int i = 0; i < lines.length; i++) {
            UiRect line = layout.rect("menu.line" + i);
            ui.text(lines[i], line.x(), line.y() + 5f * s,
                    Math.max(1f, 1.4f * s), TEXT);
        }

        if (ui.button(BACK, layout.rect("menu.back"), "VOLVER", style, true)) {
            game.returnToMenu();
        }
        marker(BACK, layout.rect("menu.back"));
        endPanel();
    }

    private void title(String text, String id, float baseScale, Vec4 color) {
        UiRect rect = layout.rect(id);
        textCenteredShadow(text, rect, baseScale * scale(), color);
    }

    private void textCentered(String text, String id, float baseScale, Vec4 color) {
        ui.textCentered(text, layout.rect(id), Math.max(1f, baseScale * scale()), color);
    }

    private void textCenteredShadow(String text, UiRect rect, float size, Vec4 color) {
        float shadow = Math.max(1f, size * 0.35f);
        ui.textCentered(text, rect.translate(shadow, shadow), size, BLACK);
        ui.textCentered(text, rect, size, color);
    }

    private void marker(UiId id, UiRect rect) {
        if (!ui.isFocused(id) && !ui.isHovered(id)) {
            return;
        }
        float s = scale();
        float size = Math.max(4f, 8f * s);
        ui.rect(rect.x() + 12f * s, rect.centerY() - size * 0.5f, size, size, ACCENT);
    }
}
