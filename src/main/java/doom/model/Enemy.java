package doom.model;

import mandarina.math.Vec3;

/**
 * Estado de un enemigo.
 *
 * <p>Tres tipos: el bruto golpea de cerca, el tirador dispara proyectiles a
 * distancia y el explosivo persigue y detona al acercarse. La vida es mutable
 * para que el arma del jugador pueda matarlos.</p>
 */
public final class Enemy {

    /** Puntuación por matar un bruto. */
    public static final int BRUTE_SCORE = 100;

    /** Puntuación por matar un tirador. */
    public static final int SHOOTER_SCORE = 150;

    /** Puntuación por matar un explosivo antes de que detone. */
    public static final int EXPLODER_SCORE = 200;

    /** Daño del golpe del bruto. */
    public static final float BRUTE_DAMAGE = 12f;

    /** Daño del proyectil del tirador. */
    public static final float SHOOTER_DAMAGE = 8f;

    /** Daño de la explosión del gato explosivo. */
    public static final float EXPLODER_DAMAGE = 38f;

    /** Radio de la explosión en metros. */
    public static final float EXPLOSION_RADIUS = 4.2f;

    /** Segundos que tarda el explosivo en detonar desde que se enciende. */
    public static final float FUSE_TIME = 1.15f;

    private final Type type;
    private final float speed;
    private final float maxHealth;
    private final float damage;
    private final float cooldownBase;
    private final float range;
    private final float hitRadius;
    private final float visualWidth;
    private final float visualHeight;
    private final float explosionRadius;

    private float health;
    private float cooldown;
    private float fuse = -1f;
    private float verticalVelocity;
    private boolean grounded;
    private State state = State.CHASE;
    private int rampIndex = -1;
    private float blockedTime;
    private float detourTime;
    private float detourSign = 1f;
    private Vec3 detourDirection;
    private Vec3 progressAnchor;
    private float progressTimer;

    private Enemy(Type type, float speed, float health, float damage, float cooldown,
                  float range, float hitRadius, float visualWidth, float visualHeight,
                  float explosionRadius) {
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
        this.explosionRadius = explosionRadius;
    }

    /**
     * Bruto: rápido, resistente y de corto alcance.
     *
     * @param speed velocidad de persecución
     * @return enemigo configurado
     */
    public static Enemy brute(float speed) {
        return new Enemy(Type.BRUTE, speed, 80f, BRUTE_DAMAGE, 1f, 2.2f, 0.9f, 1.45f, 1.75f, 0f);
    }

    /**
     * Tirador: lento, frágil y de largo alcance.
     *
     * @param speed velocidad de reposicionamiento
     * @return enemigo configurado
     */
    public static Enemy shooter(float speed) {
        return new Enemy(Type.SHOOTER, speed, 50f, SHOOTER_DAMAGE, 2f, 8f, 0.8f, 1.35f, 1.5f, 0f);
    }

    /**
     * Explosivo: persigue al jugador y enciende una mecha al acercarse.
     *
     * <p>Si el jugador lo mata antes de la detonación, otorga puntos. Si la
     * mecha termina, explota y desaparece sin puntuación.</p>
     *
     * @param speed velocidad de persecución
     * @return enemigo configurado
     */
    public static Enemy exploder(float speed) {
        return new Enemy(Type.EXPLODER, speed, 60f, EXPLODER_DAMAGE, 0f, 2.8f,
                0.85f, 1.45f, 1.55f, EXPLOSION_RADIUS);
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

    /** @return {@code true} si es el enemigo que detona al acercarse */
    public boolean exploder() {
        return type == Type.EXPLODER;
    }

    /** @return radio de la explosión; cero para los enemigos que no explotan */
    public float explosionRadius() {
        return explosionRadius;
    }

    /** @return {@code true} si la mecha ya se encendió */
    public boolean fuseBurning() {
        return fuse >= 0f;
    }

    /** @return segundos que quedan de mecha; cero si no está encendida */
    public float fuseRemaining() {
        return Math.max(0f, fuse);
    }

    /** Enciende la mecha si aún no estaba activa. */
    public void igniteFuse() {
        if (fuse < 0f) {
            fuse = FUSE_TIME;
            state = State.FUSE;
        }
    }

    /**
     * Consume tiempo de mecha.
     *
     * @param deltaSeconds tiempo del paso fijo
     * @return {@code true} si la mecha ha terminado y toca detonar
     */
    public boolean tickFuse(float deltaSeconds) {
        if (fuse < 0f) {
            return false;
        }
        fuse = Math.max(0f, fuse - deltaSeconds);
        return fuse <= 0f;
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

    /** @return {@code true} si está apoyado en el suelo o una rampa */
    public boolean grounded() {
        return grounded;
    }

    /**
     * @param grounded si está apoyado en el suelo
     */
    public void grounded(boolean grounded) {
        this.grounded = grounded;
    }

    /** @return índice de la rampa a la que está encomendado, o -1 */
    public int rampIndex() {
        return rampIndex;
    }

    /**
     * Fija la rampa que está subiendo para no cambiar de ruta a mitad de camino.
     *
     * @param rampIndex índice de la rampa, o -1 para soltarla
     */
    public void rampIndex(int rampIndex) {
        this.rampIndex = rampIndex;
    }

    /** @return segundos que lleva empujando contra un obstáculo */
    public float blockedTime() {
        return blockedTime;
    }

    /**
     * @param blockedTime segundos empujando contra un obstáculo
     */
    public void blockedTime(float blockedTime) {
        this.blockedTime = blockedTime;
    }

    /** @return segundos que le quedan de rodeo lateral */
    public float detourTime() {
        return detourTime;
    }

    /**
     * @param detourTime segundos de rodeo lateral
     */
    public void detourTime(float detourTime) {
        this.detourTime = detourTime;
    }

    /** @return sentido del rodeo: {@code 1} izquierda, {@code -1} derecha */
    public float detourSign() {
        return detourSign;
    }

    /**
     * @param detourSign sentido del rodeo
     */
    public void detourSign(float detourSign) {
        this.detourSign = detourSign;
    }

    /** @return dirección fija seguida durante el rodeo, o {@code null} */
    public Vec3 detourDirection() {
        return detourDirection;
    }

    /**
     * @param detourDirection dirección fija del rodeo, o {@code null}
     */
    public void detourDirection(Vec3 detourDirection) {
        this.detourDirection = detourDirection;
    }

    /** @return punto de referencia para medir el progreso */
    public Vec3 progressAnchor() {
        return progressAnchor;
    }

    /**
     * @param progressAnchor punto de referencia para medir el progreso
     */
    public void progressAnchor(Vec3 progressAnchor) {
        this.progressAnchor = progressAnchor;
    }

    /** @return segundos desde que se tomó el punto de referencia */
    public float progressTimer() {
        return progressTimer;
    }

    /**
     * @param progressTimer segundos desde el último punto de referencia
     */
    public void progressTimer(float progressTimer) {
        this.progressTimer = progressTimer;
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
        return switch (type) {
            case BRUTE -> BRUTE_SCORE;
            case SHOOTER -> SHOOTER_SCORE;
            case EXPLODER -> EXPLODER_SCORE;
        };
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
        return new Vec3(ground.x(), ground.y() + 0.8f, ground.z());
    }

    /** Punto del suelo a partir del centro del cuerpo del enemigo. */
    public static Vec3 groundOf(Vec3 center) {
        return new Vec3(center.x(), center.y() - 0.8f, center.z());
    }

    /** Tipos de enemigo. */
    public enum Type {
        BRUTE,
        SHOOTER,
        EXPLODER
    }

    /** Estados posibles del enemigo. */
    public enum State {
        CHASE,
        ATTACK,
        FUSE,
        DEAD
    }
}
