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

    private final Type type;
    private final float amount;

    /**
     * @param type   qué recupera
     * @param amount puntos de vida o balas de reserva
     */
    public Pickup(Type type, float amount) {
        this.type = type;
        this.amount = amount;
    }

    public Type type() {
        return type;
    }

    public float amount() {
        return amount;
    }
}
