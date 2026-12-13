package doom.model;

/**
 * Capas de colisión compartidas por el juego.
 *
 * <p>Centralizarlas evita que cada sistema repita el mismo número mágico y deja
 * preparado el terreno para añadir capas nuevas sin tocar el resto.</p>
 */
public final class CollisionLayers {

    /** Capa de paredes, suelo y techo. */
    public static final int WORLD = 1;

    private CollisionLayers() {
    }
}
