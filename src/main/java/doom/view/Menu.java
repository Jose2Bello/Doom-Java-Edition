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

    private static final Vec4 ACCENT = new Vec4(1.0f, 0.72f, 0.30f, 1f);
    private static final Vec4 TEXT = new Vec4(0.92f, 0.95f, 0.99f, 1f);
    private static final Vec4 MUTED = new Vec4(0.62f, 0.68f, 0.78f, 1f);
    private static final Vec4 SHADE = new Vec4(0f, 0f, 0f, 0.58f);

    private final UiStyle style = UiStyle.defaults();

    private Ui ui;
    private UiLayout layout;
    private GameSession session;
    private Game game;
    private HighScoreTable highScores;
    private Input input;
    private Window window;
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

    private void beginPanel() {
        ui.layer(UiLayer.MENU);
        ui.modal(true);
        ui.rect(new UiRect(0, 0, window.width(), window.height()), SHADE);
        UiRect panel = layout.rect("menu");
        ui.panel(panel, style);
        ui.rect(panel.x(), panel.y(), panel.width(), 4, ACCENT);
    }

    private void endPanel() {
        ui.layer(UiLayer.DEFAULT);
    }

    private void drawMainMenu() {
        beginPanel();
        ui.textCentered("DOOM JAVA EDITION", layout.rect("menu.title"), 2.4f, ACCENT);
        ui.textCentered(String.format(Locale.ROOT, "RECORD %06d", highScores.bestScore()),
                layout.rect("menu.best"), 1.6f, MUTED);

        boolean start = ui.button(START, layout.rect("menu.start"), "JUGAR", style, true);
        boolean scores = ui.button(SCORES, layout.rect("menu.scores"),
                "PUNTUACIONES", style, true);
        boolean controls = ui.button(CONTROLS, layout.rect("menu.controls"),
                "CONTROLES", style, true);
        boolean exit = ui.button(EXIT, layout.rect("menu.exit"), "SALIR", style, true);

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
        ui.textCentered("PAUSA", layout.rect("menu.title"), 2.8f, ACCENT);

        boolean resume = ui.button(CONTINUE, layout.rect("menu.continue"),
                "CONTINUAR", style, true);
        boolean restart = ui.button(RESTART, layout.rect("menu.restart"),
                "REINICIAR", style, true);
        boolean menu = ui.button(MAIN_MENU, layout.rect("menu.menu"),
                "MENU", style, true);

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
        ui.textCentered("GAME OVER", layout.rect("menu.title"), 2.8f, ACCENT);
        ui.textCentered(String.format(Locale.ROOT, "PUNTOS %06d", session.score()),
                layout.rect("menu.score"), 2f, TEXT);
        ui.textCentered(String.format(Locale.ROOT, "OLEADA %02d   BAJAS %02d",
                        session.wave(), session.kills()),
                layout.rect("menu.wave"), 1.6f, MUTED);
        drawInitials();
        ui.textCentered("FLECHAS CAMBIAN INICIALES - ENTER GUARDA",
                layout.rect("menu.hint"), 1.3f, MUTED);

        boolean save = ui.button(SAVE, layout.rect("menu.save"), "GUARDAR", style, true);
        boolean retry = ui.button(RETRY, layout.rect("menu.retry"),
                "REINTENTAR", style, true);
        boolean menu = ui.button(MAIN_MENU, layout.rect("menu.menu"),
                "MENU", style, true);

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
        UiRect area = layout.rect("menu.initials");
        float boxWidth = 60f;
        float boxHeight = 70f;
        float gap = 12f;
        float total = boxWidth * 3 + gap * 2;
        float x = area.x() + (area.width() - total) * 0.5f;
        float y = area.y() + (area.height() - boxHeight) * 0.5f;

        for (int i = 0; i < 3; i++) {
            UiRect box = new UiRect(x + i * (boxWidth + gap), y, boxWidth, boxHeight);
            boolean selected = i == session.initialSlot();
            ui.rect(box, selected ? style.backgroundPressed() : style.background());
            ui.border(box, selected ? ACCENT : style.border(), 2);
            ui.textCentered(String.valueOf(session.initials().charAt(i)), box, 3.4f,
                    selected ? ACCENT : TEXT);
            UiInteraction hit = ui.interact(INITIAL_IDS[i], box);
            if (hit.clicked()) {
                session.initialSlot(i);
            }
        }
    }

    private void drawScores() {
        beginPanel();
        ui.textCentered("PUNTUACIONES", layout.rect("menu.title"), 2.4f, ACCENT);

        List<ScoreEntry> entries = highScores.entries();
        for (int i = 0; i < 10; i++) {
            UiRect row = layout.rect("menu.score" + i);
            if (i < entries.size()) {
                ScoreEntry entry = entries.get(i);
                String line = String.format(Locale.ROOT, "%02d  %s  %06d  OLEADA %02d  %s",
                        i + 1, entry.initials(), entry.score(), entry.wave(),
                        entry.formattedDate());
                ui.text(line, row.x(), row.y() + 6, 1.4f, i == 0 ? ACCENT : TEXT);
            } else if (i == 0) {
                ui.textCentered("SIN PUNTUACIONES", row, 1.6f, MUTED);
            }
        }

        boolean retry = ui.button(RETRY, layout.rect("menu.retry"),
                "REINTENTAR", style, true);
        boolean back = ui.button(BACK, layout.rect("menu.back"), "VOLVER", style, true);

        if (retry) {
            game.restartRun();
        } else if (back) {
            game.returnToMenu();
        }
        endPanel();
    }

    private void drawControls() {
        beginPanel();
        ui.textCentered("CONTROLES", layout.rect("menu.title"), 2.4f, ACCENT);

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
        for (int i = 0; i < lines.length; i++) {
            UiRect line = layout.rect("menu.line" + i);
            ui.text(lines[i], line.x(), line.y() + 6, 1.5f, TEXT);
        }

        if (ui.button(BACK, layout.rect("menu.back"), "VOLVER", style, true)) {
            game.returnToMenu();
        }
        endPanel();
    }
}
