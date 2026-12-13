package doom.model;

/**
 * Objeto recogible: botiquín o caja de munición.
 */
public final class Pickup {

    /** Tipos de recogible. */
    public enum Type {
        HEALTH,
        AMMO
    }

    private static final float DEFAULT_BASE_HEIGHT = 0.45f;

    private final Type type;
    private final float amount;
    private final float baseY;

    /**
     * @param type   qué recupera
     * @param amount puntos de vida o balas de reserva
     */
    public Pickup(Type type, float amount) {
        this(type, amount, DEFAULT_BASE_HEIGHT);
    }

    /**
     * @param type   qué recupera
     * @param amount puntos de vida o balas de reserva
     * @param baseY  altura central sobre la que flota
     */
    public Pickup(Type type, float amount, float baseY) {
        this.type = type;
        this.amount = amount;
        this.baseY = baseY;
    }

    public Type type() {
        return type;
    }

    public float amount() {
        return amount;
    }

    /** @return altura central sobre la que flota el recogible */
    public float baseY() {
        return baseY;
    }
}
