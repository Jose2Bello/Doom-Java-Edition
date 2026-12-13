package doom.model;

/**
 * Objeto recogible: botiquin o caja de municion.
 */
public final class Pickup {

    /** Tipos de recogible. */
    public enum Tipo {
        VIDA,
        MUNICION
    }

    private final Tipo tipo;
    private final float cantidad;

    /**
     * @param tipo     que recupera
     * @param cantidad puntos de vida o balas de reserva
     */
    public Pickup(Tipo tipo, float cantidad) {
        this.tipo = tipo;
        this.cantidad = cantidad;
    }

    public Tipo tipo() {
        return tipo;
    }

    public float cantidad() {
        return cantidad;
    }
}
