package doom.app;

import java.util.Objects;

/**
 * Estado mutable de la partida actual.
 *
 * <p>Se registra como servicio. La vista lo consulta para dibujar HUD y menús,
 * y los sistemas lo usan para saber si deben simular. La clase coordina tres
 * piezas con responsabilidades propias: los contadores de la partida, las
 * iniciales del jugador y los temporizadores visuales del HUD.</p>
 */
public final class GameSession {

    private final RunStats stats = new RunStats();
    private final Initials initials = new Initials();
    private final UiFeedback feedback = new UiFeedback();

    private GameState state = GameState.MENU;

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
        return stats.score();
    }

    /**
     * @param amount puntos a sumar
     */
    public void addScore(int amount) {
        stats.addScore(amount);
    }

    /** @return oleada actual */
    public int wave() {
        return stats.wave();
    }

    /** Avanza a la siguiente oleada. */
    public void nextWave() {
        stats.nextWave();
    }

    /** @return enemigos eliminados en la partida */
    public int kills() {
        return stats.kills();
    }

    /** Suma una baja. */
    public void addKill() {
        stats.addKill();
    }

    /** @return identificador de la partida; cambia al reiniciar */
    public int runId() {
        return stats.runId();
    }

    /** @return iniciales que se guardarán */
    public String initials() {
        return initials.value();
    }

    /**
     * @param initials tres letras
     */
    public void initials(String initials) {
        this.initials.value(initials);
    }

    /** @return índice de la letra seleccionada, de 0 a 2 */
    public int initialSlot() {
        return initials.slot();
    }

    /**
     * @param slot índice de la letra seleccionada
     */
    public void initialSlot(int slot) {
        initials.slot(slot);
    }

    /**
     * Cambia la letra seleccionada.
     *
     * @param delta +1 o -1
     */
    public void cycleInitial(int delta) {
        initials.cycle(delta);
    }

    /**
     * Mueve el selector de letra.
     *
     * @param delta +1 o -1
     */
    public void moveInitialSlot(int delta) {
        initials.moveSlot(delta);
    }

    /** Vuelve las iniciales a {@code AAA}. */
    public void resetInitials() {
        initials.reset();
    }

    /** @return {@code true} si la puntuación de esta partida ya se guardó */
    public boolean scoreSaved() {
        return stats.scoreSaved();
    }

    /**
     * @param scoreSaved si la puntuación ya se guardó
     */
    public void scoreSaved(boolean scoreSaved) {
        stats.scoreSaved(scoreSaved);
    }

    /** @return segundos restantes del marcador de impacto */
    public float hitMarker() {
        return feedback.hitMarker();
    }

    /**
     * @param seconds duración del marcador de impacto
     */
    public void hitMarker(float seconds) {
        feedback.hitMarker(seconds);
    }

    /** @return segundos restantes del flash de daño */
    public float damageFlash() {
        return feedback.damageFlash();
    }

    /**
     * @param seconds duración del flash de daño
     */
    public void flashDamage(float seconds) {
        feedback.flashDamage(seconds);
    }

    /** @return segundos restantes del aviso de oleada */
    public float waveBanner() {
        return feedback.waveBanner();
    }

    /**
     * @param seconds duración del aviso de oleada
     */
    public void waveBanner(float seconds) {
        feedback.waveBanner(seconds);
    }

    /** Empieza una partida nueva y reinicia todos los contadores. */
    public void startRun() {
        stats.reset();
        initials.reset();
        feedback.reset();
        state = GameState.PLAYING;
    }

    /**
     * Avanza los temporizadores visuales.
     *
     * @param deltaSeconds tiempo real del frame
     */
    public void update(float deltaSeconds) {
        feedback.update(deltaSeconds);
    }
}
