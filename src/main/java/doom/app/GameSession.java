package doom.app;

import java.util.Locale;
import java.util.Objects;

/**
 * Estado mutable de la partida actual.
 *
 * <p>Se registra como servicio. La vista lo consulta para dibujar HUD y menús,
 * y los sistemas lo usan para saber si deben simular.</p>
 */
public final class GameSession {

    private GameState state = GameState.MENU;
    private int score;
    private int wave;
    private int kills;
    private int runId;
    private String initials = "AAA";
    private int initialSlot;
    private boolean scoreSaved;
    private float hitMarker;
    private float damageFlash;
    private float waveBanner;

    /** @return estado actual */
    public GameState state() {
        return state;
    }

    /**
     * @param state nuevo estado
     */
    public void state(GameState state) {
        this.state = Objects.requireNonNull(state, "state");
    }

    /** @return puntuación de la partida actual */
    public int score() {
        return score;
    }

    /**
     * @param amount puntos a sumar
     */
    public void addScore(int amount) {
        if (amount > 0) {
            score += amount;
        }
    }

    /** @return oleada actual */
    public int wave() {
        return wave;
    }

    /** Avanza a la siguiente oleada. */
    public void nextWave() {
        wave++;
    }

    /** @return enemigos eliminados en la partida */
    public int kills() {
        return kills;
    }

    /** Suma una baja. */
    public void addKill() {
        kills++;
    }

    /** @return identificador de la partida; cambia al reiniciar */
    public int runId() {
        return runId;
    }

    /** @return iniciales que se guardarán */
    public String initials() {
        return initials;
    }

    /**
     * @param initials tres letras
     */
    public void initials(String initials) {
        this.initials = normalizeInitials(initials);
    }

    /** @return índice de la letra seleccionada, de 0 a 2 */
    public int initialSlot() {
        return initialSlot;
    }

    /**
     * @param slot índice de la letra seleccionada
     */
    public void initialSlot(int slot) {
        this.initialSlot = Math.max(0, Math.min(2, slot));
    }

    /**
     * Cambia la letra seleccionada.
     *
     * @param delta +1 o -1
     */
    public void cycleInitial(int delta) {
        char[] chars = initials.toCharArray();
        int value = chars[initialSlot] - 'A';
        value = Math.floorMod(value + delta, 26);
        chars[initialSlot] = (char) ('A' + value);
        initials = new String(chars);
    }

    /**
     * Mueve el selector de letra.
     *
     * @param delta +1 o -1
     */
    public void moveInitialSlot(int delta) {
        initialSlot = Math.floorMod(initialSlot + delta, 3);
    }

    /** Vuelve las iniciales a {@code AAA}. */
    public void resetInitials() {
        initials = "AAA";
        initialSlot = 0;
    }

    /** @return {@code true} si la puntuación de esta partida ya se guardó */
    public boolean scoreSaved() {
        return scoreSaved;
    }

    /**
     * @param scoreSaved si la puntuación ya se guardó
     */
    public void scoreSaved(boolean scoreSaved) {
        this.scoreSaved = scoreSaved;
    }

    /** @return segundos restantes del marcador de impacto */
    public float hitMarker() {
        return hitMarker;
    }

    /**
     * @param seconds duración del marcador de impacto
     */
    public void hitMarker(float seconds) {
        this.hitMarker = Math.max(0, seconds);
    }

    /** @return segundos restantes del flash de daño */
    public float damageFlash() {
        return damageFlash;
    }

    /**
     * @param seconds duración del flash de daño
     */
    public void flashDamage(float seconds) {
        this.damageFlash = Math.max(0, seconds);
    }

    /** @return segundos restantes del aviso de oleada */
    public float waveBanner() {
        return waveBanner;
    }

    /**
     * @param seconds duración del aviso de oleada
     */
    public void waveBanner(float seconds) {
        this.waveBanner = Math.max(0, seconds);
    }

    /** Empieza una partida nueva y reinicia todos los contadores. */
    public void startRun() {
        score = 0;
        wave = 0;
        kills = 0;
        scoreSaved = false;
        hitMarker = 0;
        damageFlash = 0;
        waveBanner = 0;
        resetInitials();
        runId++;
        state = GameState.PLAYING;
    }

    /**
     * Avanza los temporizadores visuales.
     *
     * @param deltaSeconds tiempo real del frame
     */
    public void update(float deltaSeconds) {
        if (!Float.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }
        hitMarker = Math.max(0, hitMarker - deltaSeconds);
        damageFlash = Math.max(0, damageFlash - deltaSeconds);
        waveBanner = Math.max(0, waveBanner - deltaSeconds);
    }

    private static String normalizeInitials(String value) {
        Objects.requireNonNull(value, "initials");
        String upper = value.toUpperCase(Locale.ROOT);
        if (!upper.matches("[A-Z]{3}")) {
            throw new IllegalArgumentException("Las iniciales deben ser tres letras A-Z: " + value);
        }
        return upper;
    }
}
