package doom.audio;

/** Reproductor sin salida de audio, para tests y entornos silenciosos. */
public final class SilentSoundPlayer implements SoundPlayer {

    @Override
    public void play(Sound sound) {
        // Sin salida: no hace nada.
    }
}
