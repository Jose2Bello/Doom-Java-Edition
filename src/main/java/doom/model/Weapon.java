package doom.model;

/**
 * Arma del jugador con cadencia, cargador y reserva.
 *
 * <p>El cargador limita los disparos seguidos y la reserva limita cuántas veces
 * se puede recargar. Al recargar se pasa munición de la reserva al cargador.</p>
 */
public final class Weapon {

    /** Daño del culatazo cuando no queda munición. */
    public static final float MELEE_DAMAGE = 30f;

    /** Alcance del culatazo en metros. */
    public static final float MELEE_RANGE = 2.4f;

    /** Segundos entre culatazos. */
    public static final float MELEE_COOLDOWN = 0.9f;

    private static final int MAGAZINE_SIZE = 8;
    private static final float RELOAD_SECONDS = 1.4f;
    private static final int INITIAL_RESERVE = 40;
    private static final float FIRE_ANIMATION = 0.45f;

    private final float damage;
    private final float cooldown;
    private final float range;
    private final int capacity;
    private final float reloadSeconds;
    private final int initialReserve;
    private final int maxReserve;

    private int ammo;
    private int reserve;
    private boolean reloading;
    private float timer;
    private float reloadTimer;
    private float fireAnim;
    private float meleeTimer;

    /** Crea la escopeta por defecto: 8 cartuchos, 40 de reserva y 1,4 s de recarga. */
    public Weapon() {
        this(70f, 0.8f, 30f, MAGAZINE_SIZE, RELOAD_SECONDS, INITIAL_RESERVE);
    }

    /**
     * @param damage        daño por disparo
     * @param cooldown      segundos entre disparos
     * @param range         alcance máximo
     * @param capacity      balas por cargador
     * @param reloadSeconds segundos que tarda la recarga
     */
    public Weapon(float damage, float cooldown, float range,
            int capacity, float reloadSeconds) {
        this(damage, cooldown, range, capacity, reloadSeconds, capacity * 5);
    }

    /**
     * @param damage        daño por disparo
     * @param cooldown      segundos entre disparos
     * @param range         alcance máximo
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
        this.initialReserve = Math.max(0, reserve);
        this.reserve = this.initialReserve;
        this.maxReserve = Math.max(this.reserve, this.capacity * 8);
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

    /** @return capacidad máxima de la reserva */
    public int maxReserve() {
        return maxReserve;
    }

    /** @return {@code true} si se está recargando */
    public boolean reloading() {
        return reloading;
    }

    /** @return fracción de recarga completada, de 0 a 1 */
    public float reloadProgress() {
        if (!reloading) {
            return 1f;
        }
        return 1f - Math.max(0f, reloadTimer) / reloadSeconds;
    }

    /** @return {@code true} si está en la animación de disparo */
    public boolean firing() {
        return fireAnim > 0f;
    }

    /** @return progreso de la animación de disparo, de 0 a 1 */
    public float fireAnimProgress() {
        if (fireAnim <= 0f) {
            return 1f;
        }
        return 1f - fireAnim / FIRE_ANIMATION;
    }

    /** @return {@code true} si puede disparar ahora mismo */
    public boolean canFire() {
        return !reloading && ammo > 0 && timer <= 0f;
    }

    /** @return {@code true} si puede usar el culatazo de emergencia */
    public boolean canMelee() {
        return !reloading && ammo == 0 && reserve == 0 && meleeTimer <= 0f;
    }

    /**
     * @param deltaSeconds tiempo real del frame
     */
    public void update(float deltaSeconds) {
        if (!Float.isFinite(deltaSeconds) || deltaSeconds <= 0) {
            return;
        }
        timer = Math.max(0f, timer - deltaSeconds);
        fireAnim = Math.max(0f, fireAnim - deltaSeconds);
        meleeTimer = Math.max(0f, meleeTimer - deltaSeconds);

        if (reloading) {
            reloadTimer -= deltaSeconds;
            if (reloadTimer <= 0f) {
                reloading = false;
                int needed = capacity - ammo;
                int available = Math.min(needed, reserve);
                ammo += available;
                reserve -= available;
            }
        }
    }

    /** Consume una bala y reinicia el enfriamiento. */
    public void fire() {
        if (ammo > 0) {
            ammo--;
        }
        timer = cooldown;
        fireAnim = FIRE_ANIMATION;
    }

    /**
     * Lanza un culatazo de emergencia sin gastar munición.
     *
     * @return {@code true} si se ejecutó
     */
    public boolean melee() {
        if (!canMelee()) {
            return false;
        }
        meleeTimer = MELEE_COOLDOWN;
        fireAnim = FIRE_ANIMATION;
        return true;
    }

    /**
     * Empieza la recarga si hay balas en la reserva.
     *
     * @return {@code true} si se inició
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
     * Agrega munición a la reserva.
     *
     * @param rounds balas a sumar
     * @return {@code true} si se agregó algo
     */
    public boolean addReserve(int rounds) {
        if (rounds <= 0) {
            return false;
        }
        int before = reserve;
        reserve = Math.min(maxReserve, reserve + rounds);
        return reserve != before;
    }

    /**
     * Añade munición empezando por el cargador y siguiendo por la reserva.
     *
     * <p>Así una caja no se desperdicia cuando la reserva está llena pero
     * todavía queda hueco en el cargador.</p>
     *
     * @param rounds balas a sumar
     * @return {@code true} si se añadió algo
     */
    public boolean addAmmo(int rounds) {
        if (rounds <= 0) {
            return false;
        }
        int beforeAmmo = ammo;
        int beforeReserve = reserve;
        int toMagazine = Math.min(capacity - ammo, rounds);
        ammo += toMagazine;
        rounds -= toMagazine;
        reserve = Math.min(maxReserve, reserve + rounds);
        return ammo != beforeAmmo || reserve != beforeReserve;
    }

    /** Deja el arma lista, con cargador lleno y la reserva inicial. */
    public void reset() {
        timer = 0f;
        reloading = false;
        reloadTimer = 0f;
        fireAnim = 0f;
        meleeTimer = 0f;
        ammo = capacity;
        reserve = initialReserve;
    }
}
