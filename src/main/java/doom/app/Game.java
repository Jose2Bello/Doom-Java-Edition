package doom.app;

import doom.model.Level;
import doom.model.Player;
import doom.score.HighScoreTable;
import doom.score.ScoreEntry;
import mandarina.collision.CollisionWorld;
import mandarina.core.EngineControl;
import mandarina.core.EngineLog;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.ecs.World;
import mandarina.input.Input;
import mandarina.math.Vec3;

/**
 * Máquina de estados del juego y operaciones de partida.
 *
 * <p>Centraliza el paso entre menú, partida, pausa y game over, además de
 * capturar o liberar el cursor y pausar el motor. Los botones de los menús
 * llaman a estos métodos en vez de tocar el estado directamente.</p>
 */
@EngineModule(id = "game", priority = 940, autoInstall = false)
public final class Game implements FreeStep {

    private World world;
    private Player player;
    private Level level;
    private CollisionWorld collision;
    private EngineControl control;
    private Input input;
    private GameSession session;
    private HighScoreTable highScores;

    @Override
    public void onStart(EngineServices services) {
        world = services.require(World.class, "game");
        player = services.require(Player.class, "game");
        level = services.require(Level.class, "game");
        collision = services.require(CollisionWorld.class, "game");
        control = services.require(EngineControl.class, "game");
        input = services.require(Input.class, "game");
        session = services.require(GameSession.class, "game");
        highScores = services.require(HighScoreTable.class, "game");
        services.register(Game.class, this);

        if (Boolean.getBoolean("doom.autostart")) {
            startNewRun();
        } else {
            session.state(GameState.MENU);
            session.resetInitials();
            syncEngine();
            EngineLog.info("game", "menú principal; pulsa JUGAR para empezar");
        }
    }

    @Override
    public void onFrame(FrameContext frame) {
        session.update((float) frame.frameDeltaSeconds());

        switch (session.state()) {
            case PLAYING -> {
                if (!player.alive()) {
                    gameOver();
                } else if (input.wasPressed("pause")) {
                    pause();
                }
            }
            case PAUSED -> {
                if (input.wasPressed("pause")) {
                    resume();
                }
            }
            case MENU -> {
                if (input.wasPressed("quit") || input.wasPressed("pause")) {
                    quit();
                }
            }
            case GAME_OVER, SCORES, CONTROLS -> {
                if (input.wasPressed("pause")) {
                    returnToMenu();
                }
            }
        }
        syncEngine();
    }

    /** Empieza o reinicia una partida completa. */
    public void startNewRun() {
        world.clear();
        Vec3 spawn = level.build(world);
        collision.rebuild();
        player.reset(spawn);
        player.yaw(level.spawnYaw());
        session.startRun();
        syncEngine();
        EngineLog.info("game", "nueva partida");
    }

    /** Reinicia la partida actual. */
    public void restartRun() {
        startNewRun();
    }

    /** Pausa la partida si está en curso. */
    public void pause() {
        if (session.state() == GameState.PLAYING) {
            session.state(GameState.PAUSED);
            syncEngine();
        }
    }

    /** Reanuda la partida pausada. */
    public void resume() {
        if (session.state() == GameState.PAUSED) {
            session.state(GameState.PLAYING);
            syncEngine();
        }
    }

    /** Vuelve al menú principal. */
    public void returnToMenu() {
        session.state(GameState.MENU);
        session.resetInitials();
        syncEngine();
    }

    /** Muestra la tabla de puntuaciones. */
    public void showScores() {
        session.state(GameState.SCORES);
        syncEngine();
    }

    /** Muestra la pantalla de controles. */
    public void showControls() {
        session.state(GameState.CONTROLS);
        syncEngine();
    }

    /** Cierra la aplicación. */
    public void quit() {
        control.requestShutdown();
    }

    /**
     * Guarda la puntuación actual con las iniciales elegidas.
     *
     * @return {@code true} si se guardó correctamente
     */
    public boolean saveScore() {
        if (session.scoreSaved()) {
            return true;
        }
        try {
            ScoreEntry entry = new ScoreEntry(
                    session.initials(), session.score(), session.wave(),
                    System.currentTimeMillis());
            highScores.add(entry);
            session.scoreSaved(true);
            session.state(GameState.SCORES);
            syncEngine();
            EngineLog.info("game", "puntuación guardada: " + entry.initials()
                    + " " + entry.score());
            return true;
        } catch (RuntimeException e) {
            EngineLog.error("game", "no se pudo guardar la puntuación", e);
            return false;
        }
    }

    /** @return sesión actual */
    public GameSession session() {
        return session;
    }

    private void gameOver() {
        session.state(GameState.GAME_OVER);
        session.scoreSaved(false);
        session.resetInitials();
        syncEngine();
        EngineLog.info("game", "game over: " + session.score() + " puntos, oleada "
                + session.wave());
    }

    private void syncEngine() {
        if (session.state() == GameState.PLAYING) {
            control.resume();
            input.setCursorCaptured(true);
        } else {
            control.pause();
            input.setCursorCaptured(false);
        }
    }

    @Override
    public void onStop() {
        if (input != null) {
            input.setCursorCaptured(false);
        }
    }
}
