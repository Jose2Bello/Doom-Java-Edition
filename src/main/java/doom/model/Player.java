package doom.model;

import mandarina.math.Vec3;

import java.util.Objects;

/**
 * Estado del jugador: posición, vida, orientación y movimiento vertical.
 *
 * <p>La lógica de movimiento vive en {@code PlayerSystem} y la mirada en
 * {@code PlayerLookSystem}. Esta clase solo guarda y valida el estado.</p>
 */
public final class Player {

    /** Vida máxima. */
    public static final float MAX_HEALTH = 100f;

    /** Segundos de invulnerabilidad después de recibir daño. */
    public static final float INVULNERABILITY = 0.6f;

    private Vec3 spawn;
    private Vec3 position;
    private float health = MAX_HEALTH;
    private float invulnerability;
    private boolean alive = true;

    private float yaw;
    private float pitch;
    private float verticalVelocity;
    private boolean grounded;

    /**
     * @param spawn centro del cuerpo al aparecer
     */
    public Player(Vec3 spawn) {
        this.spawn = Objects.requireNonNull(spawn, "spawn");
        this.position = spawn;
    }

    /** @return centro del cuerpo */
    public Vec3 position() {
        return position;
    }

    /**
     * @param position nuevo centro del cuerpo
     */
    public void position(Vec3 position) {
        this.position = Objects.requireNonNull(position, "position");
    }

    /** @return vida actual */
    public float health() {
        return health;
    }

    /** @return vida máxima */
    public float maxHealth() {
        return MAX_HEALTH;
    }

    /** @return {@code true} si sigue vivo */
    public boolean alive() {
        return alive;
    }

    /** @return segundos restantes de invulnerabilidad */
    public float invulnerability() {
        return invulnerability;
    }

    /** @return ángulo horizontal en radianes */
    public float yaw() {
        return yaw;
    }

    /**
     * @param yaw ángulo horizontal en radianes
     */
    public void yaw(float yaw) {
        this.yaw = yaw;
    }

    /** @return inclinación vertical en radianes */
    public float pitch() {
        return pitch;
    }

    /**
     * @param pitch inclinación vertical en radianes
     */
    public void pitch(float pitch) {
        this.pitch = pitch;
    }

    /** @return velocidad vertical actual */
    public float verticalVelocity() {
        return verticalVelocity;
    }

    /**
     * @param velocity velocidad vertical
     */
    public void verticalVelocity(float velocity) {
        this.verticalVelocity = velocity;
    }

    /** @return {@code true} si está apoyado en el suelo */
    public boolean grounded() {
        return grounded;
    }

    /**
     * @param grounded si está apoyado en el suelo
     */
    public void grounded(boolean grounded) {
        this.grounded = grounded;
    }

    /**
     * Aplica daño si no está en la ventana de invulnerabilidad.
     *
     * @param amount puntos de vida
     * @return {@code true} si el daño se aplicó
     */
    public boolean receiveDamage(float amount) {
        if (!alive || invulnerability > 0 || amount <= 0) {
            return false;
        }
        health = Math.max(0, health - amount);
        invulnerability = INVULNERABILITY;
        if (health <= 0) {
            alive = false;
        }
        return true;
    }

    /**
     * Recupera vida sin pasar del maximo.
     *
     * @param amount puntos a recuperar
     * @return {@code true} si se recupero algo
     */
    public boolean heal(float amount) {
        if (!alive || amount <= 0) {
            return false;
        }
        float antes = health;
        health = Math.min(MAX_HEALTH, health + amount);
        return health != antes;
    }

    /**
     * Avanza la ventana de invulnerabilidad.
     *
     * @param deltaSeconds tiempo del paso fijo
     */
    public void tickInvulnerability(float deltaSeconds) {
        if (invulnerability > 0 && Float.isFinite(deltaSeconds) && deltaSeconds > 0) {
            invulnerability = Math.max(0, invulnerability - deltaSeconds);
        }
    }

    /** Vuelve al punto de aparición con vida completa. */
    public void reset() {
        position = spawn;
        health = MAX_HEALTH;
        invulnerability = 0;
        alive = true;
        yaw = 0;
        pitch = 0;
        verticalVelocity = 0;
        grounded = false;
    }

    /**
     * Reinicia en un punto nuevo. Se usa al reconstruir el nivel.
     *
     * @param newSpawn nuevo centro del cuerpo
     */
    public void reset(Vec3 newSpawn) {
        spawn = Objects.requireNonNull(newSpawn, "newSpawn");
        reset();
    }
}
