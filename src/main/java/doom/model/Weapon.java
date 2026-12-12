package doom.model;

/**
 * Arma del jugador con cadencia limitada.
 *
 * <p>No tiene munición en el MVP: el límite es el enfriamiento entre disparos.</p>
 */
public final class Weapon {

    private final float damage;
    private final float cooldown;
    private final float range;
    private float timer;

    /** Crea el arma por defecto. */
    public Weapon() {
        this(25f, 0.18f, 40f);
    }

    /**
     * @param damage   daño por disparo
     * @param cooldown segundos entre disparos
     * @param range    alcance máximo
     */
    public Weapon(float damage, float cooldown, float range) {
        this.damage = damage;
        this.cooldown = cooldown;
        this.range = range;
    }

    public float damage() {
        return damage;
    }

    public float range() {
        return range;
    }

    /** @return {@code true} si puede disparar */
    public boolean ready() {
        return timer <= 0;
    }

    /**
     * @param deltaSeconds tiempo real del frame
     */
    public void update(float deltaSeconds) {
        if (Float.isFinite(deltaSeconds) && deltaSeconds > 0) {
            timer = Math.max(0, timer - deltaSeconds);
        }
    }

    /** Reinicia el enfriamiento tras disparar. */
    public void fire() {
        timer = cooldown;
    }

    /** Deja el arma lista de nuevo. */
    public void reset() {
        timer = 0;
    }
}
