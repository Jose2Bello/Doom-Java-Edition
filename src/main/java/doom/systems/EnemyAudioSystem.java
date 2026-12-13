package doom.systems;

import doom.app.GameSession;
import doom.app.GameState;
import doom.audio.Sound;
import doom.audio.SoundPlayer;
import doom.model.Enemy;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;
import mandarina.ecs.Entity;
import mandarina.ecs.World;

/**
 * Sonidos ambientales ligados a la presencia de enemigos.
 *
 * <p>Mientras haya al menos un Chipi vivo durante la partida, se repite su
 * tema. Al pausar, volver al menú o quedarse sin Chipis, el bucle se detiene.</p>
 */
@EngineModule(id = "enemy-audio", priority = 944, autoInstall = false)
public final class EnemyAudioSystem implements FreeStep {

    private static final String CHIPI_LOOP = "chipi-presence";

    private World world;
    private GameSession session;
    private SoundPlayer sounds;
    private boolean chipiLoopPlaying;

    @Override
    public void onStart(EngineServices services) {
        world = services.require(World.class, "enemy-audio");
        session = services.require(GameSession.class, "enemy-audio");
        sounds = services.require(SoundPlayer.class, "enemy-audio");
    }

    @Override
    public void onFrame(FrameContext frame) {
        boolean present = session.state() == GameState.PLAYING && hasLivingChipi();
        if (present == chipiLoopPlaying) {
            return;
        }
        chipiLoopPlaying = present;
        if (present) {
            sounds.playLoop(Sound.CHIPI, CHIPI_LOOP);
        } else {
            sounds.stopLoop(CHIPI_LOOP);
        }
    }

    @Override
    public void onStop() {
        if (sounds != null) {
            sounds.stopLoop(CHIPI_LOOP);
        }
    }

    private boolean hasLivingChipi() {
        for (Entity entity : world.query(Enemy.class)) {
            Enemy enemy = world.require(entity, Enemy.class);
            if (!enemy.dead() && enemy.type() == Enemy.Type.SHOOTER) {
                return true;
            }
        }
        return false;
    }
}
