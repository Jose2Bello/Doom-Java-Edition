package doom.audio;

/** Efectos de sonido del juego. */
public enum Sound {
    SHOOT,
    BLAST,
    MELEE,
    HIT,
    DEATH,
    HURT,
    RELOAD,
    WAVE,
    PICKUP,
    LARRY("audio/larry.wav"),
    CHIPI("audio/chipi.wav"),
    EXPLODING_CAT("audio/exploding-cat.wav"),
    MUSIC("audio/music.wav"),
    HISS;

    private final String resourcePath;

    Sound() {
        this(null);
    }

    Sound(String resourcePath) {
        this.resourcePath = resourcePath;
    }

    /**
     * @return ruta del WAV en el classpath, o {@code null} si se sintetiza
     */
    public String resourcePath() {
        return resourcePath;
    }
}
