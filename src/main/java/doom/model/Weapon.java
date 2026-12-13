package doom.model;

/**
 * Arma del jugador con cadencia, cargador y recarga.
 *
 * <p>El cargador limita los disparos seguidos. Al vaciarse o al pulsar la tecla
 * de recarga, el arma queda bloqueada durante {@code reloadSeconds} y vuelve a
 * llenarse. La reserva es infinita en esta version.</p>
 */
public final class Weapon {

    private static final int CAPACIDAD = 12;
    private static final float RECARGA = 1.1f;

    private final float damage;
    private final float cooldown;
    private final float range;
    private final int capacity;
    private final float reloadSeconds;

    private int ammo;
    private boolean reloading;
    private float timer;
    private float reloadTimer;

    /** Crea el arma por defecto: 12 balas y 1,1 s de recarga. */
    public Weapon() {
        this(25f, 0.18f, 40f, CAPACIDAD, RECARGA);
    }

    /**
     * @param damage        dano por disparo
     * @param cooldown      segundos entre disparos
     * @param range         alcance maximo
     * @param capacity      balas por cargador
     * @param reloadSeconds segundos que tarda la recarga
     */
    public Weapon(float damage, float cooldown, float range,
            int capacity, float reloadSeconds) {
        this.damage = damage;
        this.cooldown = cooldown;
        this.range = range;
        this.capacity = Math.max(1, capacity);
        this.reloadSeconds = Math.max(0.1f, reloadSeconds);
        this.ammo = this.capacity;
    }

    public float damage() {
        return damage;
    }

    public float range() {
        return range;
    }

    /** @return balas que quedan en el cargador */
    public int ammo() {
        return ammo;
    }

    /** @return capacidad del cargador */
    public int capacity() {
        return capacity;
    }

    /** @return {@code true} si se esta recargando */
    public boolean reloading() {
        return reloading;
    }

    /** @return fraccion de recarga completada, de 0 a 1 */
    public float reloadProgress() {
        if (!reloading) {
            return 1f;
        }
        return 1f - Math.max(0f, reloadTimer) / reloadSeconds;
    }

    /** @return {@code true} si puede disparar ahora mismo */
    public boolean canFire() {
        return !reloading && ammo > 0 && timer <= 0f;
    }

    /**
     * @param deltaSeconds tiempo real del frame
     */
    public void update(float deltaSeconds) {
        if (!Float.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }
        timer = Math.max(0f, timer - deltaSeconds);

        if (reloading) {
            reloadTimer -= deltaSeconds;
            if (reloadTimer <= 0f) {
                reloading = false;
                ammo = capacity;
            }
        }
    }

    /** Consume una bala y reinicia el enfriamiento. */
    public void fire() {
        if (ammo > 0) {
            ammo--;
        }
        timer = cooldown;
    }

    /**
     * Empieza la recarga si hace falta.
     *
     * @return {@code true} si se inicio
     */
    public boolean startReload() {
        if (reloading || ammo >= capacity) {
            return false;
        }
        reloading = true;
        reloadTimer = reloadSeconds;
        return true;
    }

    /** Deja el arma lista y con el cargador lleno. */
    public void reset() {
        timer = 0f;
        reloading = false;
        reloadTimer = 0f;
        ammo = capacity;
    }
}
