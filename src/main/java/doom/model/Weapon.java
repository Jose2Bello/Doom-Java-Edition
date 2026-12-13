package doom.model;

/**
 * Arma del jugador con cadencia, cargador y reserva.
 *
 * <p>El cargador limita los disparos seguidos y la reserva limita cuantas veces
 * se puede recargar. Al recargar se pasa municion de la reserva al cargador.</p>
 */
public final class Weapon {

    private static final int CAPACIDAD = 12;
    private static final float RECARGA = 1.1f;
    private static final int RESERVA_INICIAL = 60;

    private final float damage;
    private final float cooldown;
    private final float range;
    private final int capacity;
    private final float reloadSeconds;
    private final int maxReserve;

    private int ammo;
    private int reserve;
    private boolean reloading;
    private float timer;
    private float reloadTimer;

    /** Crea el arma por defecto: 12 balas, 60 de reserva y 1,1 s de recarga. */
    public Weapon() {
        this(25f, 0.18f, 40f, CAPACIDAD, RECARGA, RESERVA_INICIAL);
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
        this(damage, cooldown, range, capacity, reloadSeconds, capacity * 5);
    }

    /**
     * @param damage        dano por disparo
     * @param cooldown      segundos entre disparos
     * @param range         alcance maximo
     * @param capacity      balas por cargador
     * @param reloadSeconds segundos que tarda la recarga
     * @param reserve       balas de reserva iniciales
     */
    public Weapon(float damage, float cooldown, float range,
            int capacity, float reloadSeconds, int reserve) {
        this.damage = damage;
        this.cooldown = cooldown;
        this.range = range;
        this.capacity = Math.max(1, capacity);
        this.reloadSeconds = Math.max(0.1f, reloadSeconds);
        this.ammo = this.capacity;
        this.reserve = Math.max(0, reserve);
        this.maxReserve = Math.max(this.reserve, this.capacity * 5);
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

    /** @return balas de reserva */
    public int reserve() {
        return reserve;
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
                int necesarias = capacity - ammo;
                int disponibles = Math.min(necesarias, reserve);
                ammo += disponibles;
                reserve -= disponibles;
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
     * Empieza la recarga si hay balas en la reserva.
     *
     * @return {@code true} si se inicio
     */
    public boolean startReload() {
        if (reloading || ammo >= capacity || reserve <= 0) {
            return false;
        }
        reloading = true;
        reloadTimer = reloadSeconds;
        return true;
    }

    /**
     * Agrega municion a la reserva.
     *
     * @param balas balas a sumar
     * @return {@code true} si se agrego algo
     */
    public boolean addReserve(int balas) {
        if (balas <= 0) {
            return false;
        }
        int antes = reserve;
        reserve = Math.min(maxReserve, reserve + balas);
        return reserve != antes;
    }

    /** Deja el arma lista, con cargador y reserva llenos. */
    public void reset() {
        timer = 0f;
        reloading = false;
        reloadTimer = 0f;
        ammo = capacity;
        reserve = maxReserve;
    }
}
