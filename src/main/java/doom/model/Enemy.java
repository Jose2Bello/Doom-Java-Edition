package doom.model;

import mandarina.math.Vec3;

/**
 * Estado de un enemigo.
 *
 * <p>Dos tipos: el bruto golpea de cerca y el tirador dispara proyectiles a
 * distancia. La vida es mutable para que el arma del jugador pueda matarlos.</p>
 */
public final class Enemy {

    /** Puntuación por matar un bruto. */
    public static final int BRUTE_SCORE = 100;

    /** Puntuación por matar un tirador. */
    public static final int SHOOTER_SCORE = 150;

    /** Daño del golpe del bruto. */
    public static final float BRUTE_DAMAGE = 12f;

    /** Daño del proyectil del tirador. */
    public static final float SHOOTER_DAMAGE = 8f;

    private final Type type;
    private final float speed;
    private final float maxHealth;
    private final float damage;
    private final float cooldownBase;
    private final float range;
    private final float hitRadius;
    private final float visualWidth;
    private final float visualHeight;

    private float health;
    private float cooldown;
    private State state = State.CHASE;

    private Enemy(Type type, float speed, float health, float damage, float cooldown,
                  float range, float hitRadius, float visualWidth, float visualHeight) {
        this.type = type;
        this.speed = speed;
        this.maxHealth = health;
        this.health = health;
        this.damage = damage;
        this.cooldownBase = cooldown;
        this.cooldown = cooldown;
        this.range = range;
        this.hitRadius = hitRadius;
        this.visualWidth = visualWidth;
        this.visualHeight = visualHeight;
    }

    /**
     * Bruto: rápido, resistente y de corto alcance.
     *
     * @param speed velocidad de persecución
     * @return enemigo configurado
     */
    public static Enemy brute(float speed) {
        return new Enemy(Type.BRUTE, speed, 80f, BRUTE_DAMAGE, 1f, 2.2f, 0.9f, 0.9f, 1.6f);
    }

    /**
     * Tirador: lento, frágil y de largo alcance.
     *
     * @param speed velocidad de reposicionamiento
     * @return enemigo configurado
     */
    public static Enemy shooter(float speed) {
        return new Enemy(Type.SHOOTER, speed, 50f, SHOOTER_DAMAGE, 2f, 8f, 0.8f, 0.8f, 1.5f);
    }

    public Type type() {
        return type;
    }

    public float speed() {
        return speed;
    }

    public float health() {
        return health;
    }

    public float maxHealth() {
        return maxHealth;
    }

    public float damage() {
        return damage;
    }

    public float range() {
        return range;
    }

    public float hitRadius() {
        return hitRadius;
    }

    public float visualWidth() {
        return visualWidth;
    }

    public float visualHeight() {
        return visualHeight;
    }

    public State state() {
        return state;
    }

    /**
     * @param state nuevo estado
     */
    public void state(State state) {
        this.state = state;
    }

    /** @return {@code true} si ya no tiene vida */
    public boolean dead() {
        return state == State.DEAD || health <= 0;
    }

    /**
     * Aplica daño al enemigo.
     *
     * @param amount puntos de daño
     * @return {@code true} si el golpe lo ha matado
     */
    public boolean receiveDamage(float amount) {
        if (dead() || amount <= 0) {
            return false;
        }
        health = Math.max(0, health - amount);
        if (health <= 0) {
            state = State.DEAD;
            return true;
        }
        return false;
    }

    /** @return puntos que otorga al morir */
    public int scoreValue() {
        return type == Type.BRUTE ? BRUTE_SCORE : SHOOTER_SCORE;
    }

    /**
     * Consume tiempo de enfriamiento y avisa cuando toca atacar.
     *
     * @param deltaSeconds tiempo del paso fijo
     * @return {@code true} si el ataque está listo
     */
    public boolean attackReady(float deltaSeconds) {
        cooldown -= deltaSeconds;
        if (cooldown <= 0) {
            cooldown = cooldownBase;
            return true;
        }
        return false;
    }

    /** Posición visual centrada a partir de un punto del suelo. */
    public static Vec3 center(Vec3 ground) {
        return new Vec3(ground.x(), 0.8f, ground.z());
    }

    /** Tipos de enemigo. */
    public enum Type {
        BRUTE,
        SHOOTER
    }

    /** Estados posibles del enemigo. */
    public enum State {
        CHASE,
        ATTACK,
        DEAD
    }
}
