package doom.audio;

/** Contrato de reproducción de efectos de sonido. */
public interface SoundPlayer {

    /**
     * Reproduce un efecto sin bloquear.
     *
     * @param sound efecto a reproducir
     */
    void play(Sound sound);
}
