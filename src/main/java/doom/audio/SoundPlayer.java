package doom.audio;

/** Contrato de reproducción de efectos de sonido. */
public interface SoundPlayer {

    /**
     * Reproduce un efecto sin bloquear.
     *
     * @param sound efecto a reproducir
     */
    void play(Sound sound);

    /**
     * Empieza a repetir un sonido en bucle si no estaba ya activo.
     *
     * <p>La implementación por defecto no hace nada, para que los
     * reproductores silenciosos sigan siendo válidos.</p>
     *
     * @param sound efecto a repetir
     * @param key   identificador para poder detenerlo después
     */
    default void playLoop(Sound sound, String key) {
    }

    /**
     * Detiene un bucle previamente iniciado.
     *
     * @param key identificador usado al arrancarlo
     */
    default void stopLoop(String key) {
    }
}
