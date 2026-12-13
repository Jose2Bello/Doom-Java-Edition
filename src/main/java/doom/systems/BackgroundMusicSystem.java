package doom.systems;

import doom.audio.Sound;
import doom.audio.SoundPlayer;
import mandarina.core.EngineModule;
import mandarina.core.EngineServices;
import mandarina.core.FreeStep;
import mandarina.core.FrameContext;

/**
 * Música de fondo continua del juego.
 *
 * <p>Arranca al iniciar el motor y se mantiene en bucle durante menús, partida
 * y pausa. Se detiene al cerrar la aplicación.</p>
 */
@EngineModule(id = "background-music", priority = 2, autoInstall = false)
public final class BackgroundMusicSystem implements FreeStep {

    private static final String MUSIC_LOOP = "background-music";

    private SoundPlayer sounds;

    @Override
    public void onStart(EngineServices services) {
        sounds = services.require(SoundPlayer.class, "background-music");
        sounds.playLoop(Sound.MUSIC, MUSIC_LOOP);
    }

    @Override
    public void onFrame(FrameContext frame) {
        // El bucle lo gestiona el reproductor; no hay nada que actualizar.
    }

    @Override
    public void onStop() {
        if (sounds != null) {
            sounds.stopLoop(MUSIC_LOOP);
        }
    }
}
